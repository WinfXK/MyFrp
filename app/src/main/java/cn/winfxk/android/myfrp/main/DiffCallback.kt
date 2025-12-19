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
* Created Date: 2025/12/19  08:53 */
package cn.winfxk.android.myfrp.main

import androidx.recyclerview.widget.DiffUtil
import cn.winfxk.android.myfrp.config.FrpConfig

object DiffCallback : DiffUtil.ItemCallback<FrpConfig>() {

    override fun areItemsTheSame(oldItem: FrpConfig, newItem: FrpConfig): Boolean {
        return oldItem.key == newItem.key
    }

    override fun areContentsTheSame(oldItem: FrpConfig, newItem: FrpConfig): Boolean {
        return oldItem == newItem
    }
}