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
* Created Date: 2025/12/17  13:39 */
package cn.winfxk.android.myfrp.main

import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.os.Bundle
import android.os.IBinder
import android.text.InputType
import android.util.Log
import android.view.View
import android.view.animation.OvershootInterpolator
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.recyclerview.widget.LinearLayoutManager
import cn.winfxk.android.myfrp.BaseActivity
import cn.winfxk.android.myfrp.BatteryUtils
import cn.winfxk.android.myfrp.MyApplication
import cn.winfxk.android.myfrp.MyService
import cn.winfxk.android.myfrp.R
import cn.winfxk.android.myfrp.config.RunStatus
import cn.winfxk.android.myfrp.databinding.MainBinding
import cn.winfxk.android.mylibrary.tip.Toast
import cn.winfxk.android.mylibrary.tip.dialog.MyBuilder
import cn.winfxk.android.mylibrary.tip.dialog.Type
import cn.winfxk.android.mylibrary.tip.dialog.input.InputBuilder
import cn.winfxk.android.mylibrary.tip.dialog.list.ListBuilder
import cn.winfxk.android.mylibrary.view.menu.ModernMenuItem
import com.winfxk.lib.utils.to.objToInt

class Main : BaseActivity(), ServiceConnection {
    override val enableFullScreen: Boolean = false
    private val view by lazy { MainBinding.inflate(layoutInflater) }
    override val contentView: View by lazy { view.root }
    var service: MyService? = null
    val adapter by lazy { MainAdapter(this@Main) }
    @Volatile private var isBound = false
    val forlaunch = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) adapter.reload()
    }

    override fun initializeView() {
        view.textView1.scaleX = 0f
        view.textView1.scaleY = 0f
        view.imageView1.rotation = - 180f
        view.imageView1.animate().rotation(0f).setStartDelay(500).setDuration(800).setInterpolator(OvershootInterpolator()).start()
        view.textView1.animate().scaleX(1f).scaleY(1f).setStartDelay(500).setDuration(300).setInterpolator(OvershootInterpolator()).start()
        view.menu.apply {
            addItem {
                title = "刷新"
                iconRes = R.drawable.reload
                onClick = this@Main::reload
            }
            addItem {
                title = "创建新配置"
                iconRes = R.drawable.make
                onClick = this@Main::make
            }
            addItem {
                title = "启动"
                iconRes = R.drawable.start
                onClick = this@Main::start
            }
            addItem {
                title = "重启"
                iconRes = R.drawable.restart
                onClick = this@Main::restart
            }
            addItem {
                title = "停止"
                iconRes = R.drawable.stop
                onClick = this@Main::stop
            }
            addItem {
                title = "设置默认中央服务器"
                iconRes = R.drawable.service
                onClick = this@Main::service
            }
        }
        startFrpService()
        val intent = Intent(this, MyService::class.java)
        bindService(intent, this, BIND_AUTO_CREATE)
        view.recyclerView.adapter = adapter;
        view.recyclerView.layoutManager = LinearLayoutManager(this)
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                val builder = MyBuilder(this@Main);
                builder.type = Type.Warning
                builder.message = "确定要退出了吗？"
                builder.addButton("确定") { finish() }
                builder.addButton("取消")
                builder.show()
            }
        })
        BatteryUtils.requestIgnoreBatteryOptimizations(this)
    }


    /**
     * 服务连接回调
     */
    override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
        Log.d(tag, "服务已连接")
        val binder = service as MyService.MyBinder
        this@Main.service = binder.getService()
        isBound = true
        adapter.reload()
    }

    override fun onServiceDisconnected(name: ComponentName?) {
        Log.d(tag, "服务已断开")
        service = null
        isBound = false
    }

    private fun service(item: ModernMenuItem) {
        val builder = InputBuilder(this);
        builder.title = "默认服务器设置"
        var ip = ""
        var port = 0;
        var token = ""
        builder.add {
            hint = "请输入默认服务器IP"
            onClick = {
                ip = text;
                true
            }
        }
        builder.add {
            hint = "请输入默认服务器端口"
            text = "7000"
            view.editText.inputType = InputType.TYPE_CLASS_NUMBER
            onClick = {
                val text = text;
                val p = text.objToInt(- 1)
                if (p <= 0 && ! text.isBlank()) {
                    Toast.makeText(this@Main, "端口号只能是大于零的正整数！").show()
                    false
                } else {
                    port = p;
                    true
                }
            }
        }
        builder.add {
            hint = "请输入默认服务器Token"
            onClick = {
                token = text;
                true
            }
        }
        builder.message = "默认服务器配置"
        builder.addButton("确定") {
            if (it) return@addButton false;
            MyApplication.system["Token"] = token
            MyApplication.system["Port"] = port
            MyApplication.system["IP"] = ip
            MyApplication.system.save();
            Toast.makeText(this, "保存成功！").show()
            true
        }
        builder.addButton("取消")
        builder.show()
    }

    private fun stop(item: ModernMenuItem) {
        val service = this.service;
        if (service == null) {
            Toast.makeText(this, "Frp服务暂未启动！").show()
            return
        }
        ArrayList(adapter.currentList).forEach { service.stopFrp(it.key) }
        Toast.makeText(this, "已停止所有服务").show()
    }

    private fun restart(item: ModernMenuItem) {
        val service = this.service;
        if (service == null) {
            Toast.makeText(this, "Frp服务暂未启动！").show()
            return
        }
        val list = ArrayList(adapter.currentList);
        list.forEach { service.stopFrp(it.key) }
        list.forEach { service.startFrp(it) }
        Toast.makeText(this, "已重新启动所有服务").show()
    }

    private fun start(item: ModernMenuItem) {
        val service = this.service;
        if (service == null) {
            Toast.makeText(this, "Frp服务暂未启动！").show()
            return
        }
        ArrayList(adapter.currentList).forEach {
            val status = service.getStatus(it.key)
            if (status == RunStatus.RUNNING || status == RunStatus.STARTING) return@forEach
            service.startFrp(it)
        }
        Toast.makeText(this, "已启动所有服务").show()
    }

    private fun reload(item: ModernMenuItem) {
        Toast.makeText(this, "正在重载清单").show()
        adapter.reload()
    }

    private fun make(item: ModernMenuItem) {
        val builder = InputBuilder(this);
        var name = ""
        builder.title = "添加配置"
        builder.message = "请输入规则名称和描述"
        builder.add {
            hint = "配置名称"
            onClick = {
                name = text
                if (text.isBlank()) {
                    Toast.makeText(this@Main, "请输入配置名称！").show()
                    view.editText.requestFocus()
                    false
                } else true
            }
        }
        var hint = ""
        builder.add {
            this.hint = "配置描述"
            onClick = {
                hint = text
                if (text.isBlank()) {
                    Toast.makeText(this@Main, "请输入配置描述！").show()
                    view.editText.requestFocus()
                    false
                } else true
            }
        }
        builder.addButton("确定") {
            if (it) return@addButton false;
            val list = ListBuilder(this@Main);
            MyApplication.makeds.forEach { (name1, clazz) ->
                list.addItem {
                    text = name1
                    onClick = {
                        forlaunch.launch(Intent(this@Main, clazz).apply {
                            putExtras(Bundle().apply {
                                putString("name", name);
                                putString("hint", hint);
                            })
                        })
                        list.dismiss()
                    }
                }
            }
            list.addItem {
                text = "关闭"
                textColor = 0xff0000
                onClick = { list.dismiss() }
            }
            list.show()
            true;
        }
        builder.addButton("取消")
        builder.show()
    }

    /**
     * 启动前台服务
     * 解决 SecurityException 需要在 Manifest 声明 FOREGROUND_SERVICE 权限
     */
    private fun startFrpService() {
        val intent = Intent(this, MyService::class.java)
        try {
            startForegroundService(intent)
        } catch (e: Exception) {
            Log.e(tag, "无法启动服务: ${e.message}")
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(this)
            isBound = false
        }
    }
}