/*
 * Copyright © 2017-Present Gusev Andrew, Emelianov Andrew, Spinov Dmitry
 * [collectively referred to as the "Authors"]. All Rights Reserved.
 *
 * NOTICE: All information contained herein is, and remains, the property of the
 * Authors. The intellectual and technical concepts contained herein are
 * proprietary to the Authors and may be covered by domestic and foreign patents,
 * pending patents, and are protected by trade secret and copyright laws.
 *
 * Dissemination of this information or reproduction of this material is strictly
 * forbidden unless prior written permission is obtained from the Authors. Access
 * to the source code contained herein is hereby forbidden to anyone except
 * entities (including natural persons, corporate or unincorporated bodies, and
 * their respective representatives and successors) to whom the Authors have
 * granted express permission, and who have executed Confidentiality and
 * Non-disclosure Agreements explicitly covering such access.
 *
 * The copyright notice above does not evidence any actual or intended
 * publication or disclosure of this source code, which includes information that
 * is confidential and/or proprietary, and is a trade secret of the Authors.
 *
 * ANY REPRODUCTION, MODIFICATION, DISTRIBUTION, PUBLIC PERFORMANCE, OR PUBLIC
 * DISPLAY OF THIS SOURCE CODE WITHOUT THE EXPRESS WRITTEN CONSENT OF THE AUTHORS
 * IS STRICTLY PROHIBITED AND IN VIOLATION OF APPLICABLE LAWS AND INTERNATIONAL
 * TREATIES. THE RECEIPT OR POSSESSION OF THIS SOURCE CODE AND/OR RELATED
 * INFORMATION DOES NOT CONVEY OR IMPLY ANY RIGHTS TO REPRODUCE, DISCLOSE, OR
 * DISTRIBUTE ITS CONTENTS, OR TO MANUFACTURE, USE, OR SELL ANYTHING THAT IT MAY
 * DESCRIBE, IN WHOLE OR IN PART.
 */
package tech.solutionarchitects.testapplication

import android.app.Application
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import tech.solutionarchitects.advertisingsdk.TechAdvertising
import tech.solutionarchitects.advertisingsdk.creative.presentation.CreativeView
import tech.solutionarchitects.advertisingsdk.remoteconfig.domain.model.CoreDestination
import tech.solutionarchitects.advertisingsdk.remoteconfig.domain.model.InitConfig
import timber.log.Timber

fun log(priority: Int, message: String) {
    Timber.log(priority, message)
    Toast.makeText(TechApp.instance.applicationContext, message, Toast.LENGTH_SHORT).show()
}

fun showMessage(msg: String, textView: TextView, creativeView: CreativeView, color: Int) {
    hideMessage(textView)

    textView.text = msg
    textView.setTextColor(color)
    textView.gravity = Gravity.CENTER
    textView.layoutParams = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT,
        ViewGroup.LayoutParams.MATCH_PARENT
    )
    creativeView.addView(textView)
    // Here is the trick to store visibility state of creativeView
    // We temporarily store it in the `textView.tag` to restore it later
    // in the `hideMessage()` (see below).
    textView.tag = creativeView.visibility
    creativeView.visibility = View.VISIBLE
}

fun hideMessage(textView: TextView) {
    textView.text = ""
    textView.setTextColor(Color.BLACK)

    val parent = (textView.parent as? ViewGroup)
    parent?.apply {
        removeView(textView)
        val visibilityState = textView.tag as? Int
        visibilityState?.also { visibility = it }
    }
    textView.tag = null
}

/**
 * Created by Maxim Firsov on 21.08.2022.
 * firsoffmaxim@gmail.com
 */
class TechApp : Application() {

    companion object {
        lateinit var instance: TechApp
            private set

        const val BANNER_URL = "https://YOUR_BANNER_CREATIVE_ENDPOINT"
        const val PRODUCT_URL = "https://YOUR_PRODUCT_CREATIVE_ENDPOINT"
    }

    override fun onCreate() {
        super.onCreate()
        instance = this

        Timber.plant(Timber.DebugTree())

        TechAdvertising.init(
            storeUrl = "YOUR_STORE_URL",
            initConfig = InitConfig(
                core = CoreDestination(
                    bannerUrl = BANNER_URL,
                    productUrl = PRODUCT_URL,
                ),
            ),
            headers = mapOf(
                "Authorization" to { "Bearer YOUR_AUTH_TOKEN" },
                "User-Agent" to { "YOUR_CUSTOM_USER_AGENT" }
            ),
            debugMode = true,
            locationEnabled = false,
        )
        TechAdvertising.uid = null
    }
}

