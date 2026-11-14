package com.updaterkit.sample

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.updaterkit.UpdaterKit

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val dp = resources.displayMetrics.density
        fun px(v: Int) = (v * dp).toInt()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(px(24), px(32), px(24), px(24))
        }

        root.addView(TextView(this).apply {
            text = "UpdaterKit 接入示例"
            textSize = 20f
            setPadding(0, 0, 0, px(8))
        })

        root.addView(TextView(this).apply {
            text = "当前版本 v${UpdaterKit.currentVersion(this@MainActivity)}\n\n" +
                "打开本页即触发一次自动检查（onResume → autoCheck）。\n" +
                "下面按钮等价于「关于」页里的手动检查更新。"
            textSize = 14f
            setPadding(0, 0, 0, px(24))
        })

        root.addView(Button(this).apply {
            text = "手动检查更新"
            setOnClickListener { UpdaterKit.checkManually(this@MainActivity) }
        })

        root.addView(Button(this).apply {
            text = "打开发布页（浏览器下载兜底）"
            setOnClickListener { UpdaterKit.openDownloadPage(this@MainActivity) }
        })

        root.addView(TextView(this).apply {
            text = "接入只需三步：\n" +
                "1) settings.gradle.kts 加 include(\":updater\")\n" +
                "2) app/build.gradle.kts 加 implementation(project(\":updater\"))\n" +
                "3) Application 里 init，onResume 里 autoCheck"
            textSize = 13f
            gravity = Gravity.START
            setPadding(0, px(24), 0, 0)
        })

        setContentView(ScrollView(this).apply { addView(root) })
    }

    override fun onResume() {
        super.onResume()
        // 接入第二步：每次回到前台都检查一次（库内部已做防抖与「本次进程只弹一次」）
        UpdaterKit.autoCheck(this)
    }
}
