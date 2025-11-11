package com.mohsenniazmand.maptracer.data

const val TAG = "ForegroundWorker"
const val IS_LOCAL_SERVER = false
const val IS_DEVELOPMENT_MODE = false

//const val BASE_URL = "https://192.168.1.148:3000/"

//const val BASE_URL = "https://10.86.121.229:3000/"

//const val BASE_URL = "https://maptracer-development-url.liara.run/"
const val BASE_URL = "https://maptracer.liara.run/"

const val COMPANY_EMAIL = "map.tracer.co@gmail.com"

object SocketEvents {
    const val LOCATION_UPDATE = "locationUpdate"
    const val NEW_JOIN_REQUEST = "newJoinRequest"
    const val LEAVE_SPACE_EVENT = "leaveSpaceEvent"
    const val DELETE_SPACE_EVENT = "deleteSpaceEvent"
    const val ACCEPT_MEMBER_EVENT = "acceptMemberEvent"
    const val DECLINE_MEMBER_EVENT = "declineMemberEvent"
    const val REMOVE_MEMBER_EVENT = "removeMemberEvent"
    const val FORCE_LOGOUT = "forceLogout"
}
