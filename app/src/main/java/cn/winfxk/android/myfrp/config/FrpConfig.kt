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
* Created Date: 2025/12/17  14:46 */
package cn.winfxk.android.myfrp.config

import cn.winfxk.android.myfrp.MyApplication
import cn.winfxk.android.myfrp.main.MainViewHolder
import com.winfxk.lib.config.Config
import java.io.File
import kotlin.concurrent.Volatile

/**
 * Frp条目的配置文件
 * @param file 主配置文件的所在位置
 */
class FrpConfig(val file: File) {
    val config by lazy { Config(file) }
    val key by lazy { config.getString("SID") !! }
    val ini by lazy { File(MyApplication.frpIniDir, "$key.toml") }
    @Volatile var holder: MainViewHolder? = null;
}