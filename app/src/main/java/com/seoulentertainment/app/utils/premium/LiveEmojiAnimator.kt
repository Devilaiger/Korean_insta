package com.seoulentertainment.app.utils.premium

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.AccelerateInterpolator
import android.view.animation.BounceInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.LinearInterpolator
import android.widget.FrameLayout
import android.widget.TextView
import java.util.Random

object LiveEmojiAnimator {
    private val activeAnimators = mutableMapOf<View, AnimatorSet>()
    private val random = Random()

    fun startLiveAnimation(view: View, emojiId: String) {
        stopAnimation(view)
        if (emojiId == "none" || emojiId.isEmpty()) {
            view.visibility = View.GONE
            return
        }
        view.visibility = View.VISIBLE

        val animSet = AnimatorSet()
        when (emojiId) {
            "happy", "laugh" -> {
                // Joyful bounce
                val bounceY = ObjectAnimator.ofFloat(view, "translationY", 0f, -20f, 0f).apply {
                    duration = 800
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = BounceInterpolator()
                }
                val pulse = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.15f, 1f).apply {
                    duration = 800
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                val pulseY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.15f, 1f).apply {
                    duration = 800
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                animSet.playTogether(bounceY, pulse, pulseY)
            }
            "sad" -> {
                // Shivering/crying shake
                val shakeX = ObjectAnimator.ofFloat(view, "translationX", -2f, 2f).apply {
                    duration = 150
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = LinearInterpolator()
                }
                animSet.play(shakeX)
            }
            "angry" -> {
                // Intense vibrating shake
                val shakeX = ObjectAnimator.ofFloat(view, "translationX", -4f, 4f).apply {
                    duration = 80
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = LinearInterpolator()
                }
                val shakeY = ObjectAnimator.ofFloat(view, "translationY", -2f, 2f).apply {
                    duration = 60
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = LinearInterpolator()
                }
                animSet.playTogether(shakeX, shakeY)
            }
            "cool" -> {
                // Swagger rotation and slide
                val rotation = ObjectAnimator.ofFloat(view, "rotation", -15f, 15f).apply {
                    duration = 1000
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                animSet.play(rotation)
            }
            "love" -> {
                // Pulsating heartbeat scale
                val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.25f, 1f).apply {
                    duration = 900
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.25f, 1f).apply {
                    duration = 900
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                animSet.playTogether(scaleX, scaleY)
            }
            "fire" -> {
                // Flame flicker scale & jitter
                val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.15f, 0.95f, 1f).apply {
                    duration = 600
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = LinearInterpolator()
                }
                val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.2f, 0.9f, 1f).apply {
                    duration = 600
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = LinearInterpolator()
                }
                animSet.playTogether(scaleX, scaleY)
            }
            "rocket" -> {
                // Take off thrust animation
                val translationY = ObjectAnimator.ofFloat(view, "translationY", 0f, -80f).apply {
                    duration = 1500
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.RESTART
                    interpolator = AccelerateDecelerateInterpolator()
                }
                val alpha = ObjectAnimator.ofFloat(view, "alpha", 1f, 1f, 0f).apply {
                    duration = 1500
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.RESTART
                    interpolator = LinearInterpolator()
                }
                animSet.playTogether(translationY, alpha)
            }
            "party" -> {
                // Bouncy rotation
                val rotation = ObjectAnimator.ofFloat(view, "rotation", 0f, 360f).apply {
                    duration = 2000
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = LinearInterpolator()
                }
                val scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1f, 1.2f, 1f).apply {
                    duration = 1000
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                val scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1f, 1.2f, 1f).apply {
                    duration = 1000
                    repeatCount = ValueAnimator.INFINITE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                animSet.playTogether(rotation, scaleX, scaleY)
            }
            else -> {
                // Default slight breathing float for general emojis (wink, mindblown, thinking, ghost, clown, alien, robot, etc.)
                val floatY = ObjectAnimator.ofFloat(view, "translationY", -6f, 6f).apply {
                    duration = 1200
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    interpolator = AccelerateDecelerateInterpolator()
                }
                animSet.play(floatY)
            }
        }
        animSet.start()
        activeAnimators[view] = animSet
    }

    fun stopAnimation(view: View) {
        activeAnimators[view]?.cancel()
        activeAnimators.remove(view)
        view.translationX = 0f
        view.translationY = 0f
        view.scaleX = 1f
        view.scaleY = 1f
        view.rotation = 0f
        view.alpha = 1f
    }

    // Interactive action when tapped
    fun playTappedAction(anchorView: View, emojiId: String) {
        val root = anchorView.rootView as? ViewGroup ?: return
        val context = anchorView.context

        // 1. Play quick pop animation on the clicked view itself
        val popX = ObjectAnimator.ofFloat(anchorView, "scaleX", 1f, 1.4f, 1f).setDuration(300)
        val popY = ObjectAnimator.ofFloat(anchorView, "scaleY", 1f, 1.4f, 1f).setDuration(300)
        AnimatorSet().apply {
            playTogether(popX, popY)
            interpolator = BounceInterpolator()
            start()
        }

        // Get coordinates of the anchor view
        val location = IntArray(2)
        anchorView.getLocationInWindow(location)
        val startX = location[0] + (anchorView.width / 2)
        val startY = location[1] + (anchorView.height / 2)

        when (emojiId) {
            "love", "heart" -> spawnParticles(root, context, startX, startY, "❤️", 8)
            "sad" -> spawnParticles(root, context, startX, startY, "💧", 6, isFalling = true)
            "party" -> spawnParticles(root, context, startX, startY, "🎉", 12)
            "fire" -> spawnParticles(root, context, startX, startY, "🔥", 8)
            "wink" -> spawnParticles(root, context, startX, startY, "✨", 8)
            "ghost" -> spawnParticles(root, context, startX, startY, "👻", 4)
            "rocket" -> spawnParticles(root, context, startX, startY, "🚀", 3)
            "clown" -> spawnParticles(root, context, startX, startY, "🎈", 6)
            "alien" -> spawnParticles(root, context, startX, startY, "👾", 5)
            "robot" -> spawnParticles(root, context, startX, startY, "⚡", 6)
            else -> spawnParticles(root, context, startX, startY, "✨", 6)
        }
    }

    private fun spawnParticles(
        root: ViewGroup,
        context: Context,
        startX: Int,
        startY: Int,
        emoji: String,
        count: Int,
        isFalling: Boolean = false
    ) {
        for (i in 0 until count) {
            val tv = TextView(context).apply {
                text = emoji
                textSize = (16 + random.nextInt(12)).toFloat()
                layoutParams = FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
            root.addView(tv)

            // Adjust start position relative to root
            val rootLoc = IntArray(2)
            root.getLocationInWindow(rootLoc)
            val relX = (startX - rootLoc[0]).toFloat() - 20f
            val relY = (startY - rootLoc[1]).toFloat() - 20f

            tv.x = relX
            tv.y = relY

            // Animations
            val endX = relX + (random.nextFloat() * 300 - 150)
            val endY = if (isFalling) {
                relY + (200 + random.nextFloat() * 400)
            } else {
                relY - (200 + random.nextFloat() * 400)
            }

            val animX = ObjectAnimator.ofFloat(tv, "translationX", relX, endX).apply {
                duration = 800 + random.nextInt(400).toLong()
                interpolator = DecelerateInterpolator()
            }
            val animY = ObjectAnimator.ofFloat(tv, "translationY", relY, endY).apply {
                duration = 800 + random.nextInt(400).toLong()
                interpolator = if (isFalling) AccelerateInterpolator() else DecelerateInterpolator()
            }
            val animAlpha = ObjectAnimator.ofFloat(tv, "alpha", 1f, 0f).apply {
                duration = 800 + random.nextInt(400).toLong()
                interpolator = LinearInterpolator()
            }
            val animRotate = ObjectAnimator.ofFloat(tv, "rotation", 0f, (random.nextInt(360) - 180).toFloat()).apply {
                duration = 800 + random.nextInt(400).toLong()
            }

            AnimatorSet().apply {
                playTogether(animX, animY, animAlpha, animRotate)
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: Animator) {
                        root.removeView(tv)
                    }
                })
                start()
            }
        }
    }
}
