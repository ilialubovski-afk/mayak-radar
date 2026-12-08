package com.mayak.radar.auto

import android.content.Intent
import androidx.car.app.CarAppService
import androidx.car.app.CarContext
import androidx.car.app.Screen
import androidx.car.app.Session
import androidx.car.app.model.Action
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.car.app.validation.HostValidator
import androidx.lifecycle.lifecycleScope
import com.mayak.radar.i18n.Strings
import com.mayak.radar.viewmodel.MayakSharedStore
import kotlinx.coroutines.launch

class MayakCarAppService : CarAppService() {
    override fun createHostValidator(): HostValidator = HostValidator.ALLOW_ALL_HOSTS_VALIDATOR

    override fun onCreateSession(): Session = object : Session() {
        override fun onCreateScreen(intent: Intent): Screen = MayakCarScreen(carContext)
    }
}

class MayakCarScreen(carContext: CarContext) : Screen(carContext) {

    init {
        lifecycleScope.launch {
            MayakSharedStore.signalsFlow.collect {
                invalidate()
            }
        }
    }

    override fun onGetTemplate(): Template {
        val lang = MayakSharedStore.currentLanguage
        val signals = MayakSharedStore.signalsFlow.value
        val listBuilder = ItemList.Builder()
            .setNoItemsMessage(Strings.t("no_signals", lang))

        signals.take(6).forEach { sig ->
            val title = sig.presetCode?.let { Strings.presetText(it, lang) } ?: sig.customText
            val subtitle = "${Strings.categoryName(sig.category, lang)} · ${sig.distanceMeters}${Strings.t("meters", lang)}"
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(title)
                    .addText(subtitle)
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setSingleList(listBuilder.build())
            .setTitle("${Strings.t("app_name", lang)} · Radar")
            .setHeaderAction(Action.APP_ICON)
            .build()
    }
}
