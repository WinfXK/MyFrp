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
* Created Date: 2025/12/17  15:23 */
package cn.winfxk.android.myfrp.make

import android.view.View
import cn.winfxk.android.myfrp.BaseActivity
import cn.winfxk.android.myfrp.config.FrpConfig
import cn.winfxk.android.myfrp.databinding.MakeBaseBinding
import cn.winfxk.android.mylibrary.tip.dialog.MyBuilder
import cn.winfxk.android.mylibrary.tip.dialog.Type
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File

class BaseMaked : BaseActivity(), View.OnClickListener {
    override val enableFullScreen: Boolean = false
    private val view by lazy { MakeBaseBinding.inflate(layoutInflater) }
    override val contentView: View by lazy { view.root }
    private val path by lazy { intent.getStringExtra("config") }
    private val name by lazy { intent.getStringExtra("name") }
    private val hint by lazy { intent.getStringExtra("hint") }
    override fun initializeView() {
        animate()
        view.button1.setOnClickListener(this)
        val path = this.path;
        if (! path.isNullOrBlank()) {
            val file = File(path)
            val frp = FrpConfig(file)
            view.config.setText(frp.ini.readText())
        }
        view.back.setOnClickListener { finish() }
    }

    private fun animate() {
        view.back.translationX = 10f;
        view.back.alpha = 0f
        view.icon.alpha = 0f;
        view.icon.rotation = - 45f
        view.title.translationY = - 5f
        view.title.alpha = 0f;
        view.line3.alpha = 0f;
        scope.launch(Dispatchers.Main) {
            delay(300)
            view.back.animate().setDuration(800).alpha(1f).translationX(0f).start();
            view.icon.animate().setDuration(800).alpha(1f).rotation(0f).start();
            view.title.animate().setDuration(500).alpha(1f).translationY(0f).start();
            view.line3.animate().setDuration(800).alpha(1f).start()
        }
    }

    override fun onClick(v: View?) {
        if ((name.isNullOrBlank() || hint.isNullOrBlank()) && path.isNullOrBlank()) {
            val builder = MyBuilder(this)
            builder.title = "提示"
            builder.type = Type.Caution
            builder.message = "参数异常！请尝试重新创建！"
            builder.addButton("确定") { finish() }
            builder.show()
            return
        }
        val config = view.config.text.toString();
        if (config.isBlank()) {
            val builder = MyBuilder(this)
            builder.title = "提示"
            builder.type = Type.Caution
            builder.message = "配置不能为空！！"
            builder.addButton("确定") {
                view.config.requestFocus()
            }
            builder.show()
            return
        }
        var name = this.name;
        var hint = this.hint;
        val path = this.path;
        if (! path.isNullOrBlank()) {
            val file = File(path)
            val frp = FrpConfig(file)
            name = frp.config.getString("name");
            hint = frp.config.getString("hint");
            file.delete();
            frp.ini.delete();
        }
        SaveConfig(this, config, name !!, hint !!, "基础配置").save()
        val builder = MyBuilder(this)
        builder.title = "提示"
        builder.type = Type.Success
        builder.message = "保存成功！"
        builder.addButton("确定") {
            setResult(RESULT_OK);
            finish()
        }
        builder.show()
    }
}