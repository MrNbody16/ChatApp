package com.scm.scm.utils

import android.util.Log

class Logger {

    companion object{
        const val TAG = "SCM"
        fun log(lvl : Levels , caller : String , msg : String = "" , throwable: Throwable? = null ) {
            when (lvl) {
                Levels.W , Levels.E -> Log.e(TAG, "$caller - $msg " , throwable)
                Levels.I -> Log.i(TAG, "$caller - $msg ")
            }
        }
        fun e (caller: String , msg: String , throwable: Throwable) {
            log(Levels.E , caller , msg , throwable)
        }

        fun w (caller: String , msg: String , throwable: Throwable? = null) {
            log(Levels.W , caller , msg , throwable)
        }


        fun i (caller: String , msg: String) {
            log(Levels.I , caller , msg)
        }
    }
    enum class Levels {
        I , E , W
    }

}