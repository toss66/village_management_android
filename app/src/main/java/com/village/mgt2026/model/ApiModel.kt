package com.village.mgt2026.model

data class ApiResponse<T>(
    val code: Int,
    val message: String,
    val data: T?
)

data class LoginRequest(
    val account: String,
    val password: String,
    val loginType: String = "user"
)

data class LoginResponse(
    val id: Int,
    val account: String,
    val name: String,
    val role: Int,
    val roleName: String,
    val family_id: Int?,
    val group_id: Int?,
    val familyInfo: FamilyInfo?,
    val groupInfo: GroupInfo?,
    val token: String,
    val loginType: String
)

data class FamilyInfo(
    val family_id: String,
    val group_id: Int,
    val house_holder: String,
    val sensible_person: String?,
    val people_num: Int,
    val house_addr: String,
    val subsidy_name: String?,
    val subsidy_card: String?
)

data class GroupInfo(
    val group_id: Int,
    val village_id: Int,
    val group_name: String,
    val group_description: String?
)

data class MemberInfo(
    val member_id: String,
    val family_id: String,
    val group_id: Int,
    val village_id: Int,
    val member_name: String,
    val member_IDCard: String,
    val member_gender: Int,
    val member_age: Int,
    val member_nation: String,
    val member_telephone: String,
    val member_address: String,
    val member_political_status: String,
    val social_security_card: String,
    val is_house_holder: Int,
    val is_sensible_person: Int,
    val household_relationship: String,
    val huhao: String,
    val renhao: String,
    val cengyongming: String,
    val chusheng_addr: String,
    val jiguan_addr: String,
    val zongjiaoxinyang: String,
    val shengao: Int,
    val xuexing: String,
    val wenhuachengdu: String,
    val hunyinzhuangkuang: String,
    val bingyizhuangkuang: String,
    val fuwuchusuo: String,
    val zhiye: String,
    val update_time: String?
)

data class Family(
    val family_id: String,
    val group_id: Int,
    val house_holder: String,
    val sensible_person: String?,
    val people_num: Int,
    val house_addr: String,
    val subsidy_name: String?,
    val subsidy_card: String?
)

data class Ownership(
    val id: Int,
    val family_id: String,
    val subsidy_type: String,
    val subsidy_amount: Double,
    val subsidy_date: String,
    val subsidy_name: String?,
    val subsidy_card: String?,
    val status: Int,
    val remark: String?
)

data class Village(
    val village_id: Int,
    val village_name: String,
    val village_description: String?
)

data class Group(
    val group_id: Int,
    val village_id: Int,
    val group_name: String,
    val group_description: String?
)
