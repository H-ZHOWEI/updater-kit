package com.updaterkit.sample

import android.app.Application
import com.updaterkit.UpdaterKit

/**
 * 接入第一步：Application 里初始化一次。
 * 真实的 App 只需要把 owner/repo 换成自己的仓库。
 */
class SampleApp : Application() {
    override fun onCreate() {
        super.onCreate()
        UpdaterKit.init(
            UpdaterKit.Config(
                owner = "H-ZHOWEI",
                repo = "BiliListen",
                appName = "UpdaterKitSample"
            )
        )
    }
}
