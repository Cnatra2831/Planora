package com.example.planora.data.holidays
import com.example.planora.calendar.JalaliCalendar
import com.example.planora.calendar.JalaliDate
import com.example.planora.domain.model.*
import java.time.LocalDate
import javax.inject.Inject
class StaticHolidayRepository @Inject constructor(){
 fun holidays(year:Int,calendar:HolidayCalendar):List<Holiday> = when(calendar){
  HolidayCalendar.INTERNATIONAL->listOf(1 to "New Year's Day",5 to "International Workers' Day",12 to "Christmas Day").mapIndexed{index,(month,name)->Holiday(LocalDate.of(year,month,if(index==1)1 else if(index==2)25 else 1).toEpochDay(),calendar,name,when(name){"New Year's Day"->"سال نو میلادی";"International Workers' Day"->"روز جهانی کارگر";else->"کریسمس"})}
  HolidayCalendar.IRANIAN->listOf(Triple(1,1,"نوروز"),Triple(1,2,"نوروز"),Triple(1,3,"نوروز"),Triple(1,4,"نوروز"),Triple(1,12,"روز جمهوری اسلامی"),Triple(1,13,"روز طبیعت"),Triple(3,14,"رحلت امام خمینی"),Triple(3,15,"قیام پانزده خرداد"),Triple(11,22,"پیروزی انقلاب اسلامی"),Triple(12,29,"ملی شدن صنعت نفت")).map{(m,d,n)->val g=JalaliCalendar.toGregorian(JalaliDate(year,m,d));Holiday(g.toEpochDay(),calendar,n,n)}
 }
}
