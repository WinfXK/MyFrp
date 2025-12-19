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
* Created Date: 2025/12/17  14:26 */
package cn.winfxk.android.myfrp.main

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.annotation.DrawableRes
import androidx.recyclerview.widget.RecyclerView
import cn.winfxk.android.myfrp.R
import cn.winfxk.android.myfrp.config.FrpConfig
import cn.winfxk.android.myfrp.config.RunStatus
import cn.winfxk.android.myfrp.databinding.MainItemBinding
import cn.winfxk.android.myfrp.make.BaseMaked
import cn.winfxk.android.mylibrary.tip.Toast
import cn.winfxk.android.mylibrary.tip.dialog.MyBuilder
import cn.winfxk.android.mylibrary.tip.dialog.Type
import cn.winfxk.android.mylibrary.utils.tab.Tabable
import com.winfxk.lib.utils.className

class MainViewHolder(val main: Main, val bind: MainItemBinding = MainItemBinding.inflate(main.layoutInflater)) : RecyclerView.ViewHolder(bind.root), View.OnClickListener, View.OnLongClickListener,
    Tabable {
    var name: String
        get() = bind.textView1.text.toString()
        set(value) {
            bind.textView1.setText(value)
        }
    var hint: String
        get() = bind.textView2.text.toString()
        set(value) {
            bind.textView2.setText(value)
        }
    @setparam:DrawableRes var icon: Int
        get() = 0
        set(value) {
            bind.icon.setImageResource(value)
        }

    var config: FrpConfig? = null
        set(value) {
            field?.holder = null;
            field = value
            if (value != null) value.holder = this;
            reloadUI()
        }

    fun reloadUI(isHint: Boolean = true) {
        val config = this.config
        if (config != null) {
            name = config.config.getString("name") ?: config.key;
            if (isHint) hint = config.config.getString("hint") ?: ""
            icon = when (main.service?.getStatus(config.key) ?: RunStatus.STOPPED) {
                RunStatus.STOPPED  -> R.drawable.restart
                RunStatus.RUNNING  -> cn.winfxk.android.mylibrary.R.drawable.winfxklia_succeed
                RunStatus.STARTING -> R.drawable.starting
                RunStatus.ERROR    -> cn.winfxk.android.mylibrary.R.drawable.winfxklia_error
            }
            bind.icon.contentDescription = name
        } else {
            name = "Unknown"
            hint = "Unknown"
            icon = cn.winfxk.android.mylibrary.R.drawable.winfxklia_error
            bind.icon.contentDescription = name
        }
    }

    init {
        bind.root.setOnClickListener(this)
        bind.root.setOnLongClickListener(this)
    }

    override fun onClick(v: View?) {
        val config = this.config ?: return;
        val service = main.service ?: return;
        when (service.getStatus(config.key)) {
            RunStatus.ERROR, RunStatus.STOPPED -> {
                Toast.makeText(main, "正在启动$name").show()
                service.startFrp(config)
                reloadUI(false)
            }
            RunStatus.RUNNING                  -> {
                Toast.makeText(main, "正在停止$name").show()
                service.stopFrp(config.key)
                reloadUI(false)
            }
            RunStatus.STARTING                 -> {
                Toast.makeText(main, "$name 仍在启动中...").show()
            }
        }
    }

    override fun onLongClick(v: View?): Boolean {
        val config = this.config ?: return false;
        val service = main.service ?: return false;
        val builder = MyBuilder(main);
        builder.message = "你想干嘛？"
        builder.addButton("删除") {
            builder.notClose = true;
            builder.clearButton();
            builder.type = Type.Warning
            builder.title = "警告"
            builder.message = "您确定要删除这个配置吗？删除的配置将不可找回！"
            builder.addButton("确定") {
                service.stopFrp(config.key)
                config.ini.delete();
                config.file.delete()
                builder.notClose = true;
                builder.type = Type.Success
                builder.title = "提示"
                builder.message = "删除成功！"
                builder.clearButton()
                builder.addButton("确定")
                main.adapter.reload()
            }
            builder.addButton("取消")
        }
        builder.addButton("修改") {
            service.stopFrp(config.key)
            val post: (Class<out Activity>) -> Unit = {
                main.forlaunch.launch(Intent(main, it).apply {
                    putExtras(Bundle().apply {
                        putString("config", config.file.absolutePath)
                    })
                })
            }
            post.invoke(BaseMaked::class.java)
        }
        builder.addButton("取消")
        builder.show()
        return true
    }

    override val tag: String = "$className-${config?.key}"
}