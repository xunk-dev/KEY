package com.spacekeyboard.keyboard.designsystem.motion

import android.view.View
import android.view.ViewTreeObserver
import android.view.animation.PathInterpolator

object PanelMotion {
    const val IN_MS = 300L
    const val FRONT_SCALE = 1.06f
    const val BACK_SCALE = 0.94f
    const val REDUCED_MS = 120L

    private val ease = PathInterpolator(0.22f, 1f, 0.36f, 1f)

    fun enter(view: View, backward: Boolean, reduce: Boolean) {
        view.animate().cancel()
        val from = if (backward) BACK_SCALE else FRONT_SCALE
        view.alpha = 0f
        if (!reduce) {
            view.scaleX = from
            view.scaleY = from
        }
        view.viewTreeObserver.addOnPreDrawListener(object : ViewTreeObserver.OnPreDrawListener {
            override fun onPreDraw(): Boolean {
                val observer = view.viewTreeObserver
                if (observer.isAlive) observer.removeOnPreDrawListener(this)
                if (view.visibility != View.VISIBLE) return true
                view.pivotX = view.width / 2f
                view.pivotY = view.height / 2f
                view.animate().alpha(1f).scaleX(1f).scaleY(1f)
                    .setDuration(if (reduce) REDUCED_MS else IN_MS)
                    .setInterpolator(ease)
                    .start()
                return true
            }
        })
    }

    fun settle(view: View) {
        view.animate().cancel()
        view.alpha = 1f
        view.scaleX = 1f
        view.scaleY = 1f
    }

    fun isResting(view: View): Boolean = view.alpha == 1f && view.scaleX == 1f && view.scaleY == 1f
}
