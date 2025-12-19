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
* Created Date: 2025/12/18  08:28 */
package cn.winfxk.android.myfrp.make

import android.app.Activity
import cn.winfxk.android.myfrp.MyApplication
import com.winfxk.lib.config.Config
import com.winfxk.lib.sid.SnowflakeID
import com.winfxk.lib.utils.Tool
import java.io.File

class SaveConfig(val context: Activity, val config: String, val name: String, val hint: String, val type: String, val maked: Class<out Activity> = context.javaClass) {
    private val key by lazy { sid.nextKey() }
    fun save() {
        val config = Config(File(MyApplication.frpConfigDir, "$key.json"))
        config["name"] = name;
        config["hint"] = hint;
        config["CreateDate"] = "${Tool.getDate()} ${Tool.getTime()}"
        config["CreateTime"] = System.currentTimeMillis();
        config["SID"] = key;
        config["Maked"] = maked.name
        config["type"] = type
        config.save();
        val dns = if (this.config.contains("dnsServer")) "" else "dnsServer  = \"114.114.114.114\"\n"
        File(MyApplication.frpIniDir, "$key.toml").writeBytes("$dns${this.config}".toByteArray())
    }

    companion object {
        private val sid = SnowflakeID(1, 1)
    }
}