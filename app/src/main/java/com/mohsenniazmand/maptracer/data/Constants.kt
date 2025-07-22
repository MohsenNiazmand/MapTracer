package com.mohsenniazmand.maptracer.data

const val TAG = "ForegroundWorker"
const val APP_VERSION = "0.1.4"
const val IS_LOCAL_SERVER = true
const val IS_DEVELOPMENT_MODE = false

//const val BASE_URL = "https://maptracer.liara.run/"
const val COMPANY_EMAIL = "map.tracer.co@gmail.com"
const val BASE_URL = "https://192.168.119.229:3000/"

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
