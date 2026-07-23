package com.example.planora.ui.components
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.planora.domain.model.*
@Composable fun ProgressHeatmap(days:List<DayProgress>,modifier:Modifier=Modifier){val empty=Color(0xFFE0E0E0);val partial=Color(0xFFFFB74D);val met=Color(0xFF43A047);val missed=Color(0xFFE57373);Canvas(modifier.height(112.dp).fillMaxWidth()){val cols=7;val gap=3.dp.toPx();val cell=(size.width-gap*(cols-1))/cols;days.takeLast(42).forEachIndexed{i,d->val row=i/cols;val col=i%cols;drawRoundRect(when{d.target<=0->empty;d.met->met;d.actual>0->partial;else->missed},Offset(col*(cell+gap),row*(cell+gap)),androidx.compose.ui.geometry.Size(cell,cell),androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()))}}}
@Composable fun MonthBarChart(months:List<MonthStat>,modifier:Modifier=Modifier){val primary=androidx.compose.material3.MaterialTheme.colorScheme.primary;Canvas(modifier.height(180.dp).fillMaxWidth()){val data=months.ifEmpty{return@Canvas};val gap=6.dp.toPx();val bw=(size.width-gap*(data.size-1))/data.size;data.forEachIndexed{i,m->val h=(m.completionRate.coerceIn(0.0,1.0)*size.height).toFloat();drawRect(primary,Offset(i*(bw+gap),size.height-h),androidx.compose.ui.geometry.Size(bw,h))}}}
@Composable fun CompletionLineChart(months:List<MonthStat>,modifier:Modifier=Modifier){val primary=androidx.compose.material3.MaterialTheme.colorScheme.tertiary;Canvas(modifier.height(180.dp).fillMaxWidth()){if(months.size<2)return@Canvas;val step=size.width/(months.size-1);val pts=months.mapIndexed{i,m->Offset(i*step,size.height-(m.completionRate.coerceIn(0.0,1.0)*size.height).toFloat())};pts.zipWithNext().forEach{drawLine(primary,it.first,it.second,4.dp.toPx())};pts.forEach{drawCircle(primary,5.dp.toPx(),it)}}}
