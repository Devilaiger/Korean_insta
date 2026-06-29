package com.seoulentertainment.app.ui.insta

import android.view.MotionEvent
import android.view.View
import android.view.View.OnTouchListener
import kotlin.math.atan2

class MultiTouchListener : OnTouchListener {

    private var activePointerId = INVALID_POINTER_ID
    private var prevX = 0f
    private var prevY = 0f
    
    private var isScaleGesture = false
    private var initialSpan = 0f
    private var initialAngle = 0f
    private var initialScale = 1f
    private var initialRotation = 0f

    companion object {
        private const val INVALID_POINTER_ID = -1
    }

    override fun onTouch(view: View, event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                prevX = event.rawX
                prevY = event.rawY
                activePointerId = event.getPointerId(0)
                isScaleGesture = false
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (event.pointerCount == 2) {
                    isScaleGesture = true
                    initialSpan = getSpan(event)
                    initialAngle = getAngle(event)
                    initialScale = view.scaleX
                    initialRotation = view.rotation
                }
            }
            MotionEvent.ACTION_MOVE -> {
                val pointerIndex = event.findPointerIndex(activePointerId)
                if (pointerIndex != -1) {
                    if (isScaleGesture && event.pointerCount >= 2) {
                        val currentSpan = getSpan(event)
                        val currentAngle = getAngle(event)
                        
                        val scale = (currentSpan / initialSpan) * initialScale
                        view.scaleX = maxOf(0.5f, minOf(scale, 5.0f))
                        view.scaleY = maxOf(0.5f, minOf(scale, 5.0f))
                        
                        val angleDiff = currentAngle - initialAngle
                        view.rotation = initialRotation + Math.toDegrees(angleDiff.toDouble()).toFloat()
                    } else {
                        val deltaX = event.rawX - prevX
                        val deltaY = event.rawY - prevY
                        view.x = view.x + deltaX
                        view.y = view.y + deltaY
                        prevX = event.rawX
                        prevY = event.rawY
                    }
                }
            }
            MotionEvent.ACTION_POINTER_UP -> {
                if (event.pointerCount < 3) {
                    isScaleGesture = false
                    val newPointerIndex = if (event.actionIndex == 0) 1 else 0
                    activePointerId = event.getPointerId(newPointerIndex)
                    // Update touch start references to avoid jumping on pointer release
                    prevX = event.rawX
                    prevY = event.rawY
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activePointerId = INVALID_POINTER_ID
            }
        }
        return true
    }

    private fun getSpan(event: MotionEvent): Float {
        val x = event.getX(0) - event.getX(1)
        val y = event.getY(0) - event.getY(1)
        return kotlin.math.sqrt((x * x + y * y).toDouble()).toFloat()
    }

    private fun getAngle(event: MotionEvent): Float {
        val x = (event.getX(0) - event.getX(1)).toDouble()
        val y = (event.getY(0) - event.getY(1)).toDouble()
        return atan2(y, x).toFloat()
    }
}
