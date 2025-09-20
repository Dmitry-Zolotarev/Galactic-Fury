package com.dimazed04.galactic_fury
import java.io.File
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import java.io.InputStream
import java.lang.Thread.sleep
import java.util.Timer
import java.util.TimerTask
import kotlin.random.Random


var img: Array<Bitmap?> = arrayOfNulls(10)
var player: Entity = Entity()
var firstEnemy: Entity = Entity()
var enemies: HashSet<Entity> = HashSet()
var playerShots: HashSet<Entity> = HashSet()
var enemyShots: HashSet<Entity> = HashSet()
var HPbonuses: HashSet<Entity> = HashSet()
var PowerUPs: HashSet<Entity> = HashSet()
var timer1: Timer = Timer()
var shoot: Boolean = false
lateinit var stats: String
var W: Int = 1080
var H: Int = 1920
var score: Int = 0
lateinit var level: CustomView
var PlayerHP: Int = 100
var PlayerShootLatency: Int = 4
var EnemiesHP: Int = 50
var EnemiesSpeed: Int = 3
var EnemiesShootSpeed: Int = 50
var EnemiesShootLatency: Int = 50
var Heal: Int = 20
var powerTimer: Int = 0
var latency: Int = 0
var Damage: Int = 1
var isPaused: Boolean = false

class MainActivity : AppCompatActivity() {
    lateinit var pauseButton: TextView
    override fun onCreate(savedInstanceState: Bundle?) {
        isPaused = false
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        music.start()
        level = findViewById(R.id.level)
        LoadSprites()
        if (player.HP == 0) {
            player.HP = PlayerHP
            player.X = (W - img[5]!!.width) / 2
            player.Y = H - img[5]!!.height - 20
            player.Sprite = 5
        }
        stats = "Score: " + score.toString() + "     ♥ " + player.HP.toString()
        var i: Int = -1
        if(enemies.isEmpty()) {
            while(i < W / img[0]!!.width) {
                val enemy: Entity = Entity()
                enemy.X = i * (img[0]!!.width + 100)
                enemy.Y = img[0]!!.height + 120
                enemy.HP = EnemiesHP
                enemy.Sprite = Random.nextInt(3)
                if (i == -1) firstEnemy = enemy
                enemies.add(enemy)
                i++
            }
        }
        val task1 = object: TimerTask() {
            override fun run() { onTimer() }
        }
        pauseButton = findViewById(R.id.pauseButton)
        pauseButton.setOnClickListener { pause() }
        timer1.schedule(task1, 0, 20)
    }
    fun LoadSprites() {
        for(i in 0..8) {
            val file: InputStream = applicationContext.assets.open(i.toString() + ".png")
            img.set(i, BitmapFactory.decodeStream(file))
        }
        img.set(9, img[3])
    }
    fun onTimer() {
        if(firstEnemy.X > - img[0]!!.width - 100) {
            val enemy: Entity = Entity()
            enemy.X = firstEnemy.X - img[0]!!.width - 100
            enemy.Y = firstEnemy.Y
            enemy.HP = EnemiesHP
            enemy.Sprite = Random.nextInt(3)
            firstEnemy = enemy
            enemies.add(firstEnemy)
        }
        var Deleted_Entities: HashSet<Entity> = HashSet<Entity>()
        latency++
        for (enemy in enemies) {
            enemy.X += EnemiesSpeed
            if (enemy.X > W + img[0]!!.width) {
                enemy.Y += img[0]!!.height + 50
                enemy.X = firstEnemy.X
            }
            if (latency % EnemiesShootLatency == 0) {
                var enemyShot = Entity()
                enemyShot.X = (enemy.X + img[0]!!.width / 2)
                enemyShot.Y = (enemy.Y + img[0]!!.height)
                enemyShot.Sprite = 4
                enemyShots.add(enemyShot)
            }
            for (shot in playerShots) {
                if (shot.X + img[1]!!.width > enemy.X && shot.X < enemy.X + img[0]!!.width && shot.Y < enemy.Y + 25) {
                    Deleted_Entities.add(shot)
                    enemy.HP -= Damage
                    break
                }
            }
            if (enemy.HP <= 0) {
                score++
                val sound: MediaPlayer = MediaPlayer.create(this, R.raw.enemy_destroy)
                sound.start()
                stats = "Score: " + score.toString() + "     ♥ " + player.HP.toString()
                Deleted_Entities.add(enemy)
                val chance: Int = Random.nextInt(10)
                if (chance == 1) {
                    var HPbonus: Entity = Entity()
                    HPbonus.X = enemy.X + img[0]!!.width / 3
                    HPbonus.Y = enemy.Y + img[0]!!.height
                    HPbonus.Sprite = 6
                    HPbonuses.add(HPbonus)
                }
                else if (chance == 0 && Damage == 1) {
                    var PowerUP: Entity = Entity()
                    PowerUP.X = (enemy.X + img[0]!!.width / 3)
                    PowerUP.Y = enemy.Y + img[0]!!.height
                    PowerUP.Sprite = 7
                    PowerUPs.add(PowerUP)
                }
            }
            if (enemy.X + img[0]!!.width >= player.X && enemy.Y + img[0]!!.height >= player.Y) player.HP = 0
        }
        for  (hpbonus in HPbonuses) {
            if (hpbonus.Y > H) Deleted_Entities.add(hpbonus)
            else if (hpbonus.X >= player.X && hpbonus.Y > player.Y && hpbonus.X <= player.X + img[5]!!.width) {
                player.HP += Heal
                if (player.HP > PlayerHP) player.HP = PlayerHP
                stats = "Score: " + score.toString() + "     ♥ " + player.HP.toString()
                val sound: MediaPlayer = MediaPlayer.create(this, R.raw.hp_bonus)
                sound.start()
                Deleted_Entities.add(hpbonus)
            }
            hpbonus.Y += 10
        }
        for (powerUP in PowerUPs) {
            if (powerUP.Y > H) Deleted_Entities.add(powerUP)
            else if (powerUP.X >= player.X && powerUP.Y > player.Y && powerUP.X <= player.X + img[5]!!.width) {
                Deleted_Entities.add(powerUP)
                val sound: MediaPlayer = MediaPlayer.create(this, R.raw.power_up)
                sound.start()
                powerTimer = 1000
                Damage = 2
                img[3] = img[8]
            }
            powerUP.Y += 10
        }
        if (powerTimer > 0) powerTimer--
        else {
            Damage = 1
            img[3] = img[9]
        }
        for (enemyShot in enemyShots) {
            if (enemyShot.X >= player.X && enemyShot.Y > player.Y)
                if (enemyShot.X + 9 <= player.X + img[player.Sprite]!!.width) {
                    Deleted_Entities.add(enemyShot)
                    player.HP--
                    stats = "Score: " + score.toString() + "     ♥ " + player.HP.toString()
                }
            enemyShot.Y += EnemiesShootSpeed
            if (enemyShot.Y > H) Deleted_Entities.add(enemyShot)
        }
        for (playerShot in playerShots) {
            playerShot.Y -= 25
            if (playerShot.Y < 0) Deleted_Entities.add(playerShot)
        }
        for (entity in Deleted_Entities) {
            playerShots.remove(entity)
            enemyShots.remove(entity)
            HPbonuses.remove(entity)
            PowerUPs.remove(entity)
            enemies.remove(entity)
        }
        if (latency % 2000 == 0) {
            if(EnemiesShootSpeed < 100) EnemiesShootSpeed++;
            if(EnemiesShootLatency > 20) EnemiesShootLatency--;
            if (latency % 10000 == 0) {
                EnemiesSpeed++;
                latency = 0
            }
        }
        if (shoot && latency % PlayerShootLatency == 0)  {
            val playerShot: Entity = Entity()
            playerShot.X = player.X + img[player.Sprite]!!.width / 2 - img[3]!!.width / 2
            playerShot.Y = player.Y - 20
            playerShot.Sprite = 3
            playerShots.add(playerShot)
        }
        if (player.HP <= 0) {
            try {
                record = File(this.getExternalFilesDir(null), "score.txt").readText().toInt()
            } catch (e: Exception) {
                e.printStackTrace()
            }
            if(score > record) {
                record = score
                val file = File(this.getExternalFilesDir(null), "score.txt")
                if(file.exists()) file.delete()
                file.createNewFile()
                file.writeText(score.toString())
            }
            timer1.cancel()
            val intent = Intent(this, GameOver::class.java)
            startActivity(intent)
            finish()
        }
        level.invalidate()
    }
    fun exitToMenu() {
        android.os.Process.killProcess(android.os.Process.myPid())
    }

    fun pause() {
        if (!isPaused) {
            pauseButton.visibility = View.GONE
            isPaused = true
            timer1.cancel()
            timer1.purge()
            level.invalidate()
        }
    }
    fun resume() {
        if(isPaused && !isFinishing) {
            timer1 = Timer()
            var task = object: TimerTask() {
                override fun run() { onTimer() }
            }
            timer1.schedule(task, 300, 20)
            isPaused = false
            sleep(300)
            pauseButton.visibility = View.VISIBLE
        }
    }
    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (isPaused) {
            super.onBackPressed()
            exitToMenu()
        }
        else pause()
    }
    override fun onPause() {
        super.onPause()
        pause()
    }
}