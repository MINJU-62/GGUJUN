package com.kauproject.ggujun.ui.home

import android.content.Context
import android.os.Bundle
import android.text.style.ForegroundColorSpan
import android.util.Log
import android.view.View
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.FragmentHomeBinding
import com.kauproject.ggujun.data.repository.UserRepository
import com.kauproject.ggujun.ui.HomeViewModel
import com.kauproject.ggujun.utils.BaseFragment
import com.kauproject.ggujun.utils.MainActivity
import com.prolificinteractive.materialcalendarview.CalendarDay
import com.prolificinteractive.materialcalendarview.DayViewDecorator
import com.prolificinteractive.materialcalendarview.DayViewFacade
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject
import android.text.style.StyleSpan
import android.graphics.Typeface
import java.util.*

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding>(FragmentHomeBinding::inflate) {

    @Inject
    lateinit var userRepository: UserRepository

    private val viewModel: HomeViewModel by viewModels()

    private var eventDateMap: Map<CalendarDay, EventType> = mapOf()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (activity as? MainActivity)?.apply {
            hideTitle()
            showBottomBar()
        }

        initializeHomeCategory()
        initializeUser()
        observeViewModel()
        initializeCalendar()
    }

    private fun initializeHomeCategory() {
        childFragmentManager.beginTransaction()
            .replace(R.id.fl_home_fun, HomeCategoryFragment())
            .commit()

        (activity as? MainActivity)?.hideTitle()
        (activity as? MainActivity)?.showBottomBar()
    }

    private fun initializeUser() {
        // 최근 로그인 사용자 불러와 닉네임 및 서버 fetch 호출
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val user = userRepository.getLastLoggedInUser()
                Log.d("HomeFragment", "getLastLoggedInUser result: $user")
                user?.let {
                    Log.d("HomeFragment", "User providerId: ${it.providerId}, nickname: ${it.nickname}")
                    it.providerId?.let { id ->
                        Log.d("HomeFragment", "Calling loadUserNickname with providerId: $id")
                        viewModel.loadUserNickname(id)
                    }
                    Log.d("HomeFragment", "Calling fetchAndSaveUserInfo")
                    viewModel.fetchAndSaveUserInfo()
                } ?: run {
                    Log.d("HomeFragment", "No last logged in user found")
                }
            } catch (e: Exception) {
                Log.e("HomeFragment", "Error loading last logged in user", e)
            }
        }
    }

    private fun observeViewModel() {
        viewModel.userNickname.observe(viewLifecycleOwner) { nickname ->
            binding.tvUserNickname.text = nickname
        }

        // 캘린더 데이터 관찰
        viewModel.calendarData.observe(viewLifecycleOwner) { calendarString ->
            calendarString?.let {
                parseCalendarData(it)
                val currentMonth = getCurrentVisibleMonth()
                updateCalendarDecorators(currentMonth)
            }
        }
    }

    private fun initializeCalendar() {
        // 현재 월의 캘린더 데이터 요청
        val today = CalendarDay.today()
        viewModel.fetchCalendar(today.year, today.month, today.day)
        setupCalendar()
    }

    private fun parseCalendarData(calendarString: String) {
        try {
            val today = CalendarDay.today()
            val calendar = Calendar.getInstance()
            calendar.set(today.year, today.month - 1, 1) // 해당 월의 첫째 날로 설정

            val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
            val map = mutableMapOf<CalendarDay, EventType>()

            val trimmedString = calendarString.drop(1)

            for (i in 0 until minOf(trimmedString.length, daysInMonth)) {
                val dayValue = trimmedString[i].toString().toIntOrNull() ?: 0
                val day = i + 1 // 날짜는 1일부터 시작

                val calendarDay = CalendarDay.from(today.year, today.month, day)

                when (dayValue) {
                    1 -> map[calendarDay] = EventType.HALF
                    2 -> map[calendarDay] = EventType.COMPLETE
                }
            }

            eventDateMap = map
            Log.d("HomeFragment", "Parsed calendar data (trimmed): $eventDateMap")
        } catch (e: Exception) {
            Log.e("HomeFragment", "Error parsing calendar data", e)
            eventDateMap = emptyMap()
        }
    }

    private fun setupCalendar() {
        val selectedMonth = CalendarDay.today().month
        updateCalendarDecorators(selectedMonth)

        binding.calendarView.setTitleFormatter { day -> "${day.month}월" }

        binding.calendarView.setOnMonthChangedListener { _, date ->
            // 월이 변경될 때마다 해당 월의 데이터를 서버에서 가져오기
            viewModel.fetchCalendar(date.year, date.month, date.day)
            // 데이터가 업데이트되면 observeViewModel()에서 자동으로 캘린더가 업데이트됩니다
        }
    }

    private fun updateCalendarDecorators(month: Int) {
        binding.calendarView.removeDecorators()

        // 순서가 중요합니다 - 기본 색상을 먼저 적용하고, 이벤트 색상을 나중에 적용
        binding.calendarView.addDecorators(
            CurrentMonthDecorator(requireContext(), month), // 현재 월 기본 색상
            OtherMonthDecorator(requireContext(), month), // 다른 월 기본 색상
            CompleteDayDecorator(requireContext(), eventDateMap, month), // 이벤트 색상
            HalfDayDecorator(requireContext(), eventDateMap, month)
        )
    }

    private fun getCurrentVisibleMonth(): Int {
        return binding.calendarView.currentDate?.month ?: CalendarDay.today().month
    }

    // 완료 이벤트 데코레이터
    private class CompleteDayDecorator(
        private val context: Context,
        private val eventDateMap: Map<CalendarDay, EventType>,
        private val selectedMonth: Int
    ) : DayViewDecorator {
        private val drawable = ContextCompat.getDrawable(context, R.drawable.bg_day)

        override fun shouldDecorate(day: CalendarDay): Boolean {
            // 현재 월의 날짜이면서 완료 이벤트가 있는 경우만
            return eventDateMap[day] == EventType.COMPLETE && day.month == selectedMonth
        }

        override fun decorate(view: DayViewFacade) {
            drawable?.let { view.setBackgroundDrawable(it) }
            view.addSpan(ForegroundColorSpan(ContextCompat.getColor(context, R.color.white)))
            view.addSpan(StyleSpan(Typeface.BOLD))
        }
    }

    // 반완료 이벤트 데코레이터
    private class HalfDayDecorator(
        private val context: Context,
        private val eventDateMap: Map<CalendarDay, EventType>,
        private val selectedMonth: Int
    ) : DayViewDecorator {
        private val drawable = ContextCompat.getDrawable(context, R.drawable.bg_half_day)

        override fun shouldDecorate(day: CalendarDay): Boolean {
            // 현재 월의 날짜이면서 반절 이벤트가 있는 경우만
            return eventDateMap[day] == EventType.HALF && day.month == selectedMonth
        }

        override fun decorate(view: DayViewFacade) {
            drawable?.let { view.setBackgroundDrawable(it) }
            view.addSpan(ForegroundColorSpan(ContextCompat.getColor(context, R.color.white)))
        }
    }

    // 현재 월 날짜 데코레이터
    private class CurrentMonthDecorator(
        private val context: Context,
        private val selectedMonth: Int
    ) : DayViewDecorator {

        override fun shouldDecorate(day: CalendarDay): Boolean {
            return day.month == selectedMonth
        }

        override fun decorate(view: DayViewFacade) {
            val gray1Color = ContextCompat.getColor(context, R.color.Gray1)
            view.addSpan(ForegroundColorSpan(gray1Color))
        }
    }

    // 다른 월 날짜 데코레이터
    private class OtherMonthDecorator(
        private val context: Context,
        private val selectedMonth: Int
    ) : DayViewDecorator {

        override fun shouldDecorate(day: CalendarDay): Boolean {
            return day.month != selectedMonth
        }

        override fun decorate(view: DayViewFacade) {
            val gray3Color = ContextCompat.getColor(context, R.color.Gray3)
            view.addSpan(ForegroundColorSpan(gray3Color))
        }
    }
}

// EventType enum 정의 (별도 파일에 있어야 함)
enum class EventType {
    HALF,    // 반완료 이벤트
    COMPLETE // 완료 이벤트
}