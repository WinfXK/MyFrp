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
* Created Date: 2025/12/17  10:02 */
package cn.winfxk.android.myfrp

import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import androidx.activity.addCallback
import cn.winfxk.android.myfrp.databinding.MainActivityBinding
import cn.winfxk.android.myfrp.main.Main
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : BaseActivity() {
    private val binding by lazy { MainActivityBinding.inflate(layoutInflater) }
    override val contentView: View by lazy { binding.root }

    override fun initializeView() {
        onBackPressedDispatcher.addCallback { this.isEnabled = false; }
        prepareViews()
        scope.launch(Dispatchers.Main) {
            delay(100)
            startEntranceAnimations()
            delay(2500)
            launchActivity(Main::class.java, true)
        }
    }

    /**
     * 初始化动画前的状态
     */
    private fun prepareViews() {
        binding.imageView1.alpha = 0f
        binding.imageView1.rotation = - 180f
        binding.imageView1.scaleX = 0.5f
        binding.imageView1.scaleY = 0.5f
        binding.textView3.alpha = 0f
        binding.textView3.translationY = 100f
        binding.textView2.alpha = 0f
        binding.textView2.translationY = 150f
    }
    /**
     * 执行进场动画
     */
    private fun startEntranceAnimations() {
        binding.imageView1.animate().alpha(1f).rotation(0f).scaleX(1f).scaleY(1f).setDuration(1000).setInterpolator(OvershootInterpolator()).start()
        binding.textView3.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(300).setInterpolator(DecelerateInterpolator()).start()
        binding.textView2.animate().alpha(0.5f).translationY(0f).setDuration(1000).setStartDelay(500).setInterpolator(DecelerateInterpolator()).start()
    }
}