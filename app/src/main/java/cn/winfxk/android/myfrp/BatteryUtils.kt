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
* Created Date: 2025/12/20 09:45 */
package cn.winfxk.android.myfrp

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import cn.winfxk.android.mylibrary.tip.dialog.MyBuilder
import cn.winfxk.android.mylibrary.tip.dialog.Type

/**
 * 电池优化管理工具
 */
object BatteryUtils {

    /**
     * 检查是否已经排除了电池优化
     */
    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        return powerManager.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * 引导用户开启电池优化白名单
     */
    @SuppressLint("BatteryLife")
    fun requestIgnoreBatteryOptimizations(context: Context) {
        if (isIgnoringBatteryOptimizations(context) || MyApplication.system.getBoolean("BatteryLifeSB") == true) return
        val builder = MyBuilder(context)
        builder.type = Type.Info
        builder.title = "稳定运行建议"
        builder.message = "为了防止 Frp 服务在后台被系统误杀，建议将本程序加入电池优化白名单。"
        builder.addButton("去设置") {
            try {
                val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                intent.data = Uri.parse("package:${context.packageName}")
                context.startActivity(intent)
            } catch (e: Exception) {
                try {
                    val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                    context.startActivity(intent)
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            }
        }
        builder.addButton("取消")
        builder.addButton("不再显示") {
            MyApplication.system["BatteryLifeSB"] = true
            MyApplication.system.save();
        }
        builder.show()
    }
}