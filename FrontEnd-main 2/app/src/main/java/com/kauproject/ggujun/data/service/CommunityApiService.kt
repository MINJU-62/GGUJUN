package com.kauproject.ggujun.data.service

import com.kauproject.ggujun.data.request.PostCommentRequest
import com.kauproject.ggujun.data.request.PostPostRequest
import com.kauproject.ggujun.data.request.PostReportRequest
import com.kauproject.ggujun.data.response.GetPostFilterResponseItem
import com.kauproject.ggujun.data.response.GetPostResponse
import com.kauproject.ggujun.data.response.GetPostSearchResponseItem
import com.kauproject.ggujun.data.response.PostCommentResponse
import com.kauproject.ggujun.data.response.PostPostResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CommunityApiService {
    @POST("posts")
    suspend fun write(
        @Header ("Provider-Id") providerId : String,
        @Body request: PostPostRequest
    ):Response<PostPostResponse>

    @GET("posts")
    suspend fun getPost(
    ): Response<GetPostResponse>

    @GET("posts/search")
    suspend fun postSearch(
        @Query ("keyword") keyword : String
    ):Response<List<GetPostSearchResponseItem>>

    @GET("posts/filter")
    suspend fun postFilter(
        @Query ("jobCategory") jobCategory : String,
        @Query ("ageCategory") ageCategory : String
    ):Response<List<GetPostFilterResponseItem>>

    @DELETE("posts/{postId}")
    suspend fun postDelete(
        @Path ("postId") postId: Int?
    )

    // 댓글

    @POST("posts/{postId}/comments")
    suspend fun postComment(
        @Path ("postId") postId : Int?,
        @Query ("providerId") providerId : String?,
        @Body postCommentRequest: PostCommentRequest
    ): Response<PostCommentResponse>

    @DELETE("posts/{postId}/comments/{commentId}")
    suspend fun deleteComment(
        @Path ("commentId") commentId : Int?
    )

    // 신고

    @POST("reports/users/{userId}")
    suspend fun reportUser(
        @Path ("userId") userId : Int?,
        @Query ("providerId") providerId : String?,
        @Body postReportRequest: PostReportRequest
    )

    @POST("reports/posts/{postId}")
    suspend fun reportPost(
        @Path ("postId") postId : Int?,
        @Query ("providerId") providerId : String?,
        @Body postReportRequest: PostReportRequest
    )

    @POST("reports/comments/{commentId}")
    suspend fun reportComment(
        @Path ("commentId") commentId : Int?,
        @Query ("providerId") providerId : String?,
        @Body postReportRequest: PostReportRequest
    )
}