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
* Created by IntelliJ ID
* Author： Winfxk
* Created PCUser: Winfx 
* Web: http://winfxk.com
* Created Date: 2025/12/17  13:17 */
package cn.winfxk.android.myfrp

import android.app.Activity
import android.app.Application
import cn.winfxk.android.myfrp.make.BaseMaked
import cn.winfxk.android.myfrp.make.MakeHost
import cn.winfxk.android.myfrp.make.P2PClient
import cn.winfxk.android.myfrp.make.P2PServer
import com.winfxk.lib.config.Config
import com.winfxk.lib.sid.SnowflakeID
import com.winfxk.lib.utils.mks
import java.io.File

class MyApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val cfile = File(filesDir, "config")
        frpConfigDir = File(cfile, "main").mks()
        frpIniDir = File(cfile, "inis").mks()
        system = Config(File(cfile, "System.txt"), Config.Number)
    }

    companion object {
        lateinit var frpConfigDir: File
            private set
        lateinit var frpIniDir: File
            private set
        lateinit var system: Config
            private set
        val makeds by lazy {
            hashMapOf<String, Class<out Activity>>(
                "基础规则" to BaseMaked::class.java,
                "P2P客户端" to P2PClient::class.java,
                "P2P服务器" to P2PServer::class.java,
                "内网穿透" to MakeHost::class.java)
        }
        val sid by lazy { SnowflakeID(1, 2) }
    }
}