package com.mayak.radar.auto

import androidx.car.app.CarContext
import androidx.car.app.CarToast
import androidx.car.app.Screen
import androidx.car.app.model.Action
import androidx.car.app.model.ActionStrip
import androidx.car.app.model.ItemList
import androidx.car.app.model.ListTemplate
import androidx.car.app.model.Row
import androidx.car.app.model.Template
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.mayak.radar.data.MayakRepository
import com.mayak.radar.i18n.Strings
import com.mayak.radar.model.RadarSignal
import com.mayak.radar.model.SignalCategory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

/**
 * Android Auto Main Screen:
 * Shows up to 6 live nearby signals (safe driving list limit) with 1-tap quick response
 * and a top action button to broadcast a road/auto signal in 2 taps.
 */
class MayakCarHomeScreen(carContext: CarContext) : Screen(carContext) {

    private val repo = MayakRepository.getInstance(carContext)
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var collectJob: Job? = null

    init {
        lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                repo.startMeshAndLocation()
                collectJob = scope.launch {
                    repo.ui.collect { invalidate() }
                }
            }

            override fun onStop(owner: LifecycleOwner) {
                collectJob?.cancel()
            }

            override fun onDestroy(owner: LifecycleOwner) {
                scope.cancel()
            }
        })
    }

    override fun onGetTemplate(): Template {
        val state = repo.ui.value
        val lang = state.language

        val listBuilder = ItemList.Builder()
            .setNoItemsMessage(Strings.t("car_no_signals", lang))

        // Android Auto enforces a max of 6 items in driving lists
        state.signals.take(6).forEach { sig ->
            val text = if (sig.presetCode != null) {
                Strings.presetText(sig.presetCode, lang)
            } else sig.customText
            val cat = Strings.categoryName(sig.category, lang)
            val meta = "$cat · ${sig.distanceMeters} ${Strings.t("meters", lang)} · ${sig.remainingMinutes()} ${Strings.t("min_left", lang)}"

            listBuilder.addItem(
                Row.Builder()
                    .setTitle(text)
                    .addText(meta)
                    .setBrowsable(true)
                    .setOnClickListener {
                        screenManager.push(MayakCarRespondScreen(carContext, sig))
                    }
                    .build()
            )
        }

        val modeBadge = if (state.isUsingMeshOnly) "Mesh" else "GPS"
        val title = "${Strings.t("app_name", lang)} · $modeBadge"

        val actionStrip = ActionStrip.Builder()
            .addAction(
                Action.Builder()
                    .setTitle("+ ${Strings.t("new_signal", lang)}")
                    .setOnClickListener {
                        screenManager.push(MayakCarSendScreen(carContext))
                    }
                    .build()
            )
            .build()

        return ListTemplate.Builder()
            .setTitle(title)
            .setHeaderAction(Action.APP_ICON)
            .setActionStrip(actionStrip)
            .setSingleList(listBuilder.build())
            .build()
    }
}

/**
 * Android Auto 2-Tap Signal Broadcast Screen:
 * Safe preset road & assistance signals (auto-translated across all 10 languages).
 */
class MayakCarSendScreen(carContext: CarContext) : Screen(carContext) {

    private val repo = MayakRepository.getInstance(carContext)

    private val carPresets = listOf(
        "AUTO_JUMPSTART" to SignalCategory.AUTO,
        "AUTO_BLOCKED" to SignalCategory.AUTO,
        "HELP_TOOLS" to SignalCategory.HELP,
        "HELP_CHARGER" to SignalCategory.HELP,
        "TAXI_CENTER" to SignalCategory.TAXI,
        "FOUND_KEYS" to SignalCategory.FOUND
    )

    override fun onGetTemplate(): Template {
        val lang = repo.ui.value.language
        val listBuilder = ItemList.Builder()

        carPresets.forEach { (code, category) ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(Strings.presetText(code, lang))
                    .addText(Strings.categoryName(category, lang))
                    .setOnClickListener {
                        repo.broadcastSignal(category, code, "", 60)
                        CarToast.makeText(
                            carContext,
                            Strings.t("car_sent_toast", lang),
                            CarToast.LENGTH_SHORT
                        ).show()
                        screenManager.pop()
                    }
                    .build()
            )
        }

        return ListTemplate.Builder()
            .setTitle(Strings.t("car_send_signal", lang))
            .setHeaderAction(Action.BACK)
            .setSingleList(listBuilder.build())
            .build()
    }
}

/**
 * Android Auto 1-Tap Quick Reply Screen for a selected nearby signal.
 */
class MayakCarRespondScreen(
    carContext: CarContext,
    private val signal: RadarSignal
) : Screen(carContext) {

    private val repo = MayakRepository.getInstance(carContext)

    override fun onGetTemplate(): Template {
        val lang = repo.ui.value.language
        val listBuilder = ItemList.Builder()

        Strings.QUICK_REPLY_CODES.forEach { replyCode ->
            listBuilder.addItem(
                Row.Builder()
                    .setTitle(Strings.quickReply(replyCode, lang))
                    .setOnClickListener {
                        val thread = repo.openOrStartChat(signal)
                        repo.sendChatMessage(thread.id, "", replyCode)
                        repo.openChat(null)
                        CarToast.makeText(
                            carContext,
                            Strings.t("car_sent_toast", lang),
                            CarToast.LENGTH_SHORT
                        ).show()
                        screenManager.pop()
                    }
                    .build()
            )
        }

        val headerText = if (signal.presetCode != null) {
            Strings.presetText(signal.presetCode, lang)
        } else signal.customText

        return ListTemplate.Builder()
            .setTitle(headerText)
            .setHeaderAction(Action.BACK)
            .setSingleList(listBuilder.build())
            .build()
    }
}
