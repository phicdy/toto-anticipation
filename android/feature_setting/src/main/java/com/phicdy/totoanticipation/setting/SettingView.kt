package com.phicdy.totoanticipation.setting

interface SettingView {
    fun initView(isDeadlineNotify: Boolean)
    fun goToLicenseActivity()
    fun openPrivacyPolicy()
}
