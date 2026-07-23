package com.example.planora.widget
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import com.example.planora.R
class TodayWidgetProvider:AppWidgetProvider(){override fun onUpdate(context:Context,manager:AppWidgetManager,ids:IntArray){ids.forEach{id->val v=RemoteViews(context.packageName,R.layout.widget_today);v.setTextViewText(R.id.widget_title,context.getString(R.string.widget_today_title));v.setTextViewText(R.id.widget_body,context.getString(R.string.widget_refresh_hint));manager.updateAppWidget(id,v)}}}
