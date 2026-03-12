package com.kauproject.ggujun.ui.study.sentence.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.kauproject.ggujun.domain.model.Article

class StudySentenceViewModel : ViewModel() {

    private val _articleList = MutableLiveData<List<Article>>()
    val articleList: LiveData<List<Article>> = _articleList

    fun updateArticleList(newList: List<Article>) {
        _articleList.value = newList
    }
}
