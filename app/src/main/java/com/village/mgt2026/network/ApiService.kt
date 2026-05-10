package com.village.mgt2026.network

import com.village.mgt2026.model.*
import retrofit2.http.*

interface ApiService {

    // ==================== 登录相关 ====================
    @POST("login.php")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    // ==================== 成员相关 ====================
    @GET("member.php")
    suspend fun getMemberList(@QueryMap params: Map<String, String>? = null): ApiResponse<List<MemberInfo>>

    @GET("member.php")
    suspend fun getMemberById(@Query("member_id") memberId: Int): ApiResponse<MemberInfo>

    @POST("member.php")
    suspend fun addMember(@Body member: MemberInfo): ApiResponse<Unit>

    @PUT("member.php")
    suspend fun updateMember(@Query("member_id") memberId: Int, @Body member: MemberInfo): ApiResponse<Unit>

    @DELETE("member.php")
    suspend fun deleteMember(@Query("member_id") memberId: Int): ApiResponse<Unit>

    // ==================== 家庭相关 ====================
    @GET("family.php")
    suspend fun getFamilyList(@QueryMap params: Map<String, String>? = null): ApiResponse<List<Family>>

    @GET("family.php")
    suspend fun getFamilyById(@Query("family_id") familyId: Int): ApiResponse<Family>

    @POST("family.php")
    suspend fun addFamily(@Body family: Family): ApiResponse<Unit>

    @PUT("family.php")
    suspend fun updateFamily(@Query("family_id") familyId: Int, @Body family: Family): ApiResponse<Unit>

    @DELETE("family.php")
    suspend fun deleteFamily(@Query("family_id") familyId: Int): ApiResponse<Unit>

    // ==================== 资金相关 ====================
    @GET("ownership.php")
    suspend fun getOwnershipList(@QueryMap params: Map<String, String>? = null): ApiResponse<List<Ownership>>

    @GET("ownership.php")
    suspend fun getOwnershipById(@Query("id") ownershipId: Int): ApiResponse<Ownership>

    @POST("ownership.php")
    suspend fun addOwnership(@Body ownership: Ownership): ApiResponse<Unit>

    @PUT("ownership.php")
    suspend fun updateOwnership(@Query("id") ownershipId: Int, @Body ownership: Ownership): ApiResponse<Unit>

    @DELETE("ownership.php")
    suspend fun deleteOwnership(@Query("id") ownershipId: Int): ApiResponse<Unit>

    // ==================== 小组相关 ====================
    @GET("group.php")
    suspend fun getGroupList(): ApiResponse<List<Group>>

    // ==================== 村相关 ====================
    @GET("village.php")
    suspend fun getVillageInfo(): ApiResponse<Village>

    @PUT("village.php")
    suspend fun updateVillageInfo(@Body village: Village): ApiResponse<Unit>
}
