package com.kauproject.ggujun.ui.diary

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.RequiresApi
import androidx.core.content.ContextCompat
import com.kauproject.ggujun.R
import com.kauproject.ggujun.databinding.ItemCalendarBinding
import com.kauproject.ggujun.utils.BaseFragment
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

@RequiresApi(Build.VERSION_CODES.O)
class DiaryCalendarFragment : BaseFragment<ItemCalendarBinding>(ItemCalendarBinding::inflate) {

    private var selectedDate: LocalDate = LocalDate.now() // 디폴트로 오늘 날짜 설정

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        super.onCreateView(inflater, container, savedInstanceState)

        // 첫 로드 시 선택된 날짜가 오늘로 설정되도록 처리
        setWeek(selectedDate)

        binding.btnBefore.setOnClickListener {
            selectedDate = selectedDate.minusWeeks(1)
            setWeek(selectedDate)
        }

        binding.btnNext.setOnClickListener {
            selectedDate = selectedDate.plusWeeks(1)
            setWeek(selectedDate)
        }

        return binding.root
    }

    private fun setWeek(centerDate: LocalDate) {
        val startDate = centerDate.minusDays(3) // 현재 주의 시작일
        val yearMonth = YearMonth.from(centerDate)

        // 현재 년도와 월을 표시
        binding.tvDiaryCalendarMonth.text = "${yearMonth.year}년 ${yearMonth.monthValue}월"

        val dateTextViews = listOf(
            binding.tvDate1, binding.tvDate2, binding.tvDate3,
            binding.tvDate4, binding.tvDate5, binding.tvDate6, binding.tvDate7
        )

        val dayTextViews = listOf(
            binding.tvWeek1, binding.tvWeek2, binding.tvWeek3,
            binding.tvWeek4, binding.tvWeek5, binding.tvWeek6, binding.tvWeek7
        )

        for (i in 0 until 7) {
            val currentDate = startDate.plusDays(i.toLong()) // 각 날짜 계산
            val textView = dateTextViews[i]
            val dayView = dayTextViews[i]

            textView.text = currentDate.dayOfMonth.toString() // 날짜 표시
            dayView.text = currentDate.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, java.util.Locale.KOREAN) // 요일 표시

            textView.setOnClickListener {
                selectedDate = currentDate // 날짜 클릭 시 선택된 날짜 갱신

                // 선택된 날짜를 "MM월 dd일 일기" 형식으로 표시
                val displayDate = selectedDate.format(DateTimeFormatter.ofPattern("MM월 dd일 일기"))
                val requestDate = selectedDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))

                parentFragmentManager.setFragmentResult("date_selected", Bundle().apply {
                    putString("selected_date", displayDate)
                    putString("request_date", requestDate)
                })

                setWeek(selectedDate) // 날짜 변경 시 주간 설정을 다시 실행
            }
        }

        // 처음 로딩할 때, 선택된 날짜가 오늘이면 해당 날짜로 초기화
        val initialDate = selectedDate.format(DateTimeFormatter.ofPattern("MM월 dd일 일기"))
        parentFragmentManager.setFragmentResult("date_selected", Bundle().apply {
            putString("selected_date", initialDate)
            putString("request_date", centerDate.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")))
        })
    }
}
