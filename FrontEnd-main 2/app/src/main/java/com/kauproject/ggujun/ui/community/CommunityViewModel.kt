package com.kauproject.ggujun.ui.community

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kauproject.ggujun.data.repository.UserRepository
import com.kauproject.ggujun.data.request.PostReportRequest
import com.kauproject.ggujun.data.response.GetPostFilterResponseItem
import com.kauproject.ggujun.data.response.GetPostResponseItem
import com.kauproject.ggujun.data.response.GetPostSearchResponseItem
import com.kauproject.ggujun.data.service.CommunityApiService
import com.kauproject.ggujun.domain.model.Comment
import com.kauproject.ggujun.domain.model.PostContents
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import javax.inject.Inject

@HiltViewModel
class CommunityViewModel @Inject constructor(
    private val apiService: CommunityApiService
) : ViewModel() {

    private val _posts = MutableStateFlow<List<PostContents>>(emptyList())
    val posts: StateFlow<List<PostContents>> = _posts

    private val _providerId = MutableLiveData<String>("")
    val providerId: LiveData<String> get() = _providerId

    @Inject
    lateinit var userRepository: UserRepository

    fun fetchPosts() {
        viewModelScope.launch {
            val response = apiService.getPost()
            if (response.isSuccessful) {
                response.body()?.let { responseList ->
                    val converted = responseList.map { it.toPostContents() }
                    _posts.value = converted
                }
            }
        }
    }

    fun searchPosts(keyword: String) {
        viewModelScope.launch {
            val response = apiService.postSearch(keyword)
            if (response.isSuccessful) {
                response.body()?.let { resultList ->
                    val converted = resultList.map { it.toPostContents() }
                    _posts.value = converted
                }
            }
        }
    }

    fun filterPosts(job: String, age: String) {
        viewModelScope.launch {
            val response = apiService.postFilter(job, age)
            if (response.isSuccessful) {
                response.body()?.let { resultList ->
                    val converted = resultList.map { it.toPostContents() }
                    _posts.value = converted
                }
            }
        }
    }

    fun reportPost(postId: Int, request: PostReportRequest) {
        val currentProviderId = _providerId.value ?: return

        viewModelScope.launch {
           apiService.reportPost(postId, currentProviderId, request)
        }
    }

    fun reportUser(userId: Int, request: PostReportRequest) {
        val currentProviderId = _providerId.value ?: return

        viewModelScope.launch {
            try {
                apiService.reportUser(userId, currentProviderId, request)
            } catch (e: Exception) {
            }
        }
    }

    fun reportComment(commentId: Int, request: PostReportRequest) {
        val currentProviderId = _providerId.value ?: return

        viewModelScope.launch {
            apiService.reportPost(commentId, currentProviderId, request)
        }
    }

    fun loadUserData() {
        viewModelScope.launch {
            val localUser = userRepository.getLastLoggedInUser()
            localUser?.let {
                _providerId.postValue(it.providerId ?: "")
            }
        }
    }

    private fun GetPostResponseItem.toPostContents(): PostContents {
        return PostContents(
            postId = postId,
            writerNick = nickname,
            title = title,
            subTitle = content,
            writerProfileUrl = profileImage ?: "",
            likes = 0,
            reviewCount = 0,
            isLike = false,
            createdAt = createdAt,
            comments = comments.map { it.toDomainComment() }
        )
    }

    // 2. GetPostSearchResponseItem → PostContents
    private fun GetPostSearchResponseItem.toPostContents(): PostContents {
        return PostContents(
            postId = postId,
            writerNick = nickname, // search 결과엔 닉네임 없을 수 있음
            title = title,
            subTitle = content,
            writerProfileUrl = profileImage ?: "",
            likes = 0,
            reviewCount = 0,
            isLike = false,
            createdAt = createdAt,
            comments = emptyList()
        )
    }

    private fun GetPostFilterResponseItem.toPostContents(): PostContents {
        return PostContents(
            postId = postId,
            writerNick = nickname,
            title = title,
            subTitle = content,
            writerProfileUrl = profileImage ?: "",
            likes = 0,
            reviewCount = 0,
            isLike = false,
            createdAt = createdAt,
            comments = emptyList()
        )
    }

    private fun com.kauproject.ggujun.data.response.Comment.toDomainComment(): Comment {
        return Comment(
            nickname = nickname,
            profileImage = profileImage ?: "",
            commentId = commentId,
            content = content,
            postId = postId,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
    }
}