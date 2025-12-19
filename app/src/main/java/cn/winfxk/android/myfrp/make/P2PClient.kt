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
* Created Date: 2025/12/19  13:17 */
package cn.winfxk.android.myfrp.make

import android.view.View
import cn.winfxk.android.myfrp.BaseActivity
import cn.winfxk.android.myfrp.MyApplication
import cn.winfxk.android.myfrp.databinding.P2pClientBinding
import cn.winfxk.android.mylibrary.tip.Toast
import cn.winfxk.android.mylibrary.tip.dialog.MyBuilder
import cn.winfxk.android.mylibrary.tip.dialog.Type
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class P2PClient : BaseActivity(), View.OnClickListener {
    override val enableFullScreen: Boolean = false
    private val view by lazy { P2pClientBinding.inflate(layoutInflater) }
    override val contentView: View by lazy { view.root }
    private val name by lazy { intent.getStringExtra("name") }
    private val hint by lazy { intent.getStringExtra("hint") }
    override fun initializeView() {
        val ip = MyApplication.system.getString("IP");
        val port = MyApplication.system.getString("Port");
        val token = MyApplication.system.getString("Token");
        view.serviceIP.setText(ip ?: "")
        view.servicePort.setText(port ?: "")
        view.serviceToken.setText(token ?: "")
        view.button1.setOnClickListener(this)
        view.back.setOnClickListener { finish() }
        animate()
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
        val serviceIP = view.serviceIP.text.toString()
        if (serviceIP.isBlank()) {
            Toast.makeText(this, "请输入中央服务服务器IP").show()
            return;
        }
        val servicePort = view.servicePort.text.toString()
        if (servicePort.isBlank()) {
            Toast.makeText(this, "请输入中央服务服务器端口").show()
            return;
        }
        val serviceToken = view.serviceToken.text.toString()
        if (serviceToken.isBlank()) {
            Toast.makeText(this, "请输入中央服务服务器Token").show()
            return;
        }
        val secretkey = view.secretkey.text.toString()
        if (secretkey.isBlank()) {
            Toast.makeText(this, "请输入P2P服务器secretkey").show();
            return
        }
        val secretName = view.secretName.text.toString();
        if (secretName.isBlank()) {
            Toast.makeText(this, "请输入P2P服务器secretName").show();
            return
        }
        val localIP = view.localIP.text.toString();
        if (localIP.isBlank()) {
            Toast.makeText(this, "请输入本地监听地址").show()
            return;
        }
        val localPort = view.localPort.text.toString()
        if (localPort.isBlank()) {
            Toast.makeText(this, "请输入本地监听端口").show()
            return;
        }
        val config = """
            serverAddr = "$serviceIP"
            serverPort = $servicePort
            auth.token = "$serviceToken"
            [[visitors]]
            name = "${MyApplication.sid.nextKey()}"
            type = "xtcp"
            serverName = "$secretName"
            secretKey = "$secretkey"
            bindAddr = "$localIP"
            bindPort = $localPort
        """.trimIndent()
        SaveConfig(this, config, name !!, hint !!, "P2P客户端").save()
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