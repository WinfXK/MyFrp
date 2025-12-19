/*
* Copyright Notice
* © [2024 - 2025] Winfxk. All rights reserved.
* The software, its source code, and all related documentation are the intellectual property of Winfxk. Any reproduction or distribution of this software or any part thereof must be clearly attributed to Winfxk and the original author. Unauthorized copying, reproduction, or distribution without proper attribution is strictly prohibited.
* For inquiries, support, or to request permission for use, please contact us at:
* Email: admin@winfxk.cn
* QQ: 2508543202
* Visit our homepage for more information: http://Winfxk.cn
*
* --------- Create message ---------
* Created by IntelliJ IDEA
* Author： Winfxk
* Web: http://winfxk.com
* Created Date: 2025/12/18 09:15 */
package cn.winfxk.android.myfrp

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import cn.winfxk.android.myfrp.config.FrpConfig
import cn.winfxk.android.myfrp.config.RunStatus
import cn.winfxk.android.myfrp.main.Main
import cn.winfxk.android.mylibrary.utils.tab.Tabable
import com.winfxk.lib.utils.className
import com.winfxk.lib.utils.removeAnsiColor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.BufferedReader
import java.io.File
import java.io.InputStreamReader
import java.util.concurrent.ConcurrentHashMap

/**
 * Frp 管理核心服务
 * 使用前台服务模式以确保在后台持续运行不被系统回收
 */
class MyService : Service(), Tabable {
    private val CHANNEL_ID = "FrpServiceChannel"
    private val NOTIFICATION_ID = 1024
    val scope = CoroutineScope(Dispatchers.Default);
    private val runningProcesses = ConcurrentHashMap<String, Process>()
    private val statusMap = ConcurrentHashMap<String, RunStatus>()

    private val binder = MyBinder()

    inner class MyBinder : Binder() {
        fun getService(): MyService = this@MyService
    }

    override fun onBind(intent: Intent?): IBinder = binder

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification("Frp 管理器正在后台运行"))
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    /**
     * 启动一个 Frp 配置
     */
    fun startFrp(config: FrpConfig) {
        val id = config.key
        if (statusMap[id] == RunStatus.RUNNING) return
        statusMap[id] = RunStatus.STARTING
        scope.launch {
            withContext(Dispatchers.Main) { config.holder?.reloadUI(false) }
            try {
                Log.d(tag, "当前设备支持的 ABI: ${Build.SUPPORTED_ABIS.joinToString(", ")}")
                val binPath = "${applicationInfo.nativeLibraryDir}/libfrpc.so"
                val binFile = File(binPath)
                if (! binFile.exists()) {
                    Log.e(id, "错误：在原生库目录找不到文件 $binPath，请检查 jniLibs 配置")
                    statusMap[id] = RunStatus.ERROR
                    withContext(Dispatchers.Main) { config.holder?.reloadUI(false) }
                    return@launch
                }
                val process = ProcessBuilder(binPath, "-c", config.ini.absolutePath).directory(filesDir).redirectErrorStream(true) // 合并标准输出与错误流
                    .start()
                Log.i(tag, "[$id] 执行命令: $binFile -c $config")
                runningProcesses[id] = process
                statusMap[id] = RunStatus.RUNNING
                withContext(Dispatchers.Main) { config.holder?.reloadUI(false) }
                updateNotification("正在运行 ${getRunningCount()} 个转发任务")
                captureProcessOutput(config, process)
                val exitCode = process.waitFor()
                Log.d(id, "配置 $id 的进程已退出，代码: $exitCode")
                if (statusMap[id] != RunStatus.STOPPED) statusMap[id] = RunStatus.ERROR
                withContext(Dispatchers.Main) { config.holder?.reloadUI(false) }
                runningProcesses.remove(id)
                updateNotification("正在运行 ${getRunningCount()} 个转发任务")
            } catch (e: Exception) {
                statusMap[id] = RunStatus.ERROR
                withContext(Dispatchers.Main) { config.holder?.reloadUI(false) }
                e.printStackTrace()
            }
        }.start()
    }

    private fun captureProcessOutput(config: FrpConfig, process: Process) {
        scope.launch {
            val id = config.key
            try {
                val reader = BufferedReader(InputStreamReader(process.inputStream))
                var line: String?
                while (reader.readLine().also { line = it } != null) {
                    val log = line?.removeAnsiColor() ?: ""
                    Log.i("FrpLog-${config.key}", log)
                    withContext(Dispatchers.Main) {
                        config.holder?.hint = log
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "[$id] 日志读取线程异常: ${e.message}")
            } finally {
                Log.d(tag, "[$id] 日志读取线程已关闭")
            }
        }.start()
    }
    /**
     * 停止一个 Frp 配置
     */
    fun stopFrp(id: String) {
        runningProcesses[id]?.destroy()
        runningProcesses.remove(id)
        statusMap[id] = RunStatus.STOPPED
        updateNotification("正在运行 ${getRunningCount()} 个转发任务")
    }

    /**
     * 重启配置
     */
    fun restartFrp(config: FrpConfig) {
        stopFrp(config.key)
        startFrp(config)
    }

    /**
     * 获取指定配置的当前状态
     */
    fun getStatus(id: String): RunStatus {
        return statusMap[id] ?: RunStatus.STOPPED
    }

    /**
     * 获取所有运行中的配置数量
     */
    private fun getRunningCount(): Int = statusMap.values.count { it == RunStatus.RUNNING }

    private fun createNotificationChannel() {
        val serviceChannel = NotificationChannel(CHANNEL_ID, "Frp Service Channel", NotificationManager.IMPORTANCE_LOW)
        val manager = getSystemService(NotificationManager::class.java)
        manager?.createNotificationChannel(serviceChannel)
    }

    private fun buildNotification(content: String): Notification {
        val notificationIntent = Intent(this, Main::class.java)
        val pendingIntent = PendingIntent.getActivity(this, 0, notificationIntent, if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)

        return NotificationCompat.Builder(this, CHANNEL_ID).setContentTitle("MyFrp 控制台").setContentText(content).setSmallIcon(R.drawable.ic_launch) // 请确保图标存在
            .setContentIntent(pendingIntent).build()
    }

    private fun updateNotification(content: String) {
        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(NOTIFICATION_ID, buildNotification(content))
    }

    override fun onDestroy() {
        // 停止所有进程
        runningProcesses.values.forEach { it.destroy() }
        super.onDestroy()
    }

    override val tag: String = className
}