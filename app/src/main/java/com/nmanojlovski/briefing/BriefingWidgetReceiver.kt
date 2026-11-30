package com.nmanojlovski.briefing

import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import com.nmanojlovski.briefing.widget.BriefingWidget

// Android finds the widget through this receiver (see <receiver> in AndroidManifest.xml).
// It stays in this package on purpose: widgets already on the home screen are linked to this
// exact class name, and moving it would make them stop working.
class BriefingWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = BriefingWidget()
}
