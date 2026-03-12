package com.kauproject.ggujun.data.repository

import com.kauproject.ggujun.data.request.PostPostRequest
import com.kauproject.ggujun.data.response.GetPostResponse
import com.kauproject.ggujun.data.response.PostPostResponse
import com.kauproject.ggujun.data.service.CommunityApiService
import retrofit2.Response
import javax.inject.Inject

class CommunityRepository @Inject constructor(
    private val apiService: CommunityApiService
) {


}
