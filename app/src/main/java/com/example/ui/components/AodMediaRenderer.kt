package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Movie
import android.net.Uri
import android.os.Build
import android.view.LayoutInflater
import androidx.annotation.OptIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.R
import com.example.model.AodConfig
import com.example.model.AspectRatioPreset
import com.example.model.BuiltinArtwork
import com.example.model.ColorTintMode
import com.example.model.CornerBlurFalloff
import com.example.model.CornerStyle
import com.example.model.FrameBorderStyle
import com.example.model.ImageMotionEffect
import com.example.model.LayoutShapeConfig
import com.example.model.LoopMode
import com.example.model.MediaConfig
import com.example.model.MediaFitMode
import com.example.model.MediaShapePreset
import com.example.model.MediaSourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin

@Composable
fun AodMediaRenderer(
    config: AodConfig,
    isLowBatteryPaused: Boolean,
    modifier: Modifier = Modifier
) {
    val media = config.media
    val layout = config.layout

    val effectiveShape = remember(layout) { buildMediaShape(layout) }
    val bgColor = if (layout.pureBlackNoBg) Color.Black else Color(layout.customBgColor)

    val motionTransition = rememberInfiniteTransition(label = "media_motion")
    val motionPhase by motionTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (9000f / media.motionSpeed.coerceIn(0.25f, 3f)).toInt().coerceAtLeast(1500),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "motion_phase"
    )

    val activePhase = if (isLowBatteryPaused && media.pauseMotionOnLowBattery) 0f else motionPhase
    val amp = media.motionAmplitude

    val (animScale, animTransX, animTransY) = remember(media.imageMotionEffect, activePhase, amp) {
        when (media.imageMotionEffect) {
            ImageMotionEffect.NONE -> Triple(1f, 0f, 0f)
            ImageMotionEffect.BREATHING -> Triple(1f + sin(activePhase) * 0.055f * amp, 0f, 0f)
            ImageMotionEffect.FLOAT -> Triple(1f, 0f, sin(activePhase) * 18f * amp)
            ImageMotionEffect.KEN_BURNS -> Triple(
                1f + (0.5f + 0.5f * sin(activePhase)) * 0.14f * amp,
                cos(activePhase) * 14f * amp,
                sin(activePhase * 0.7f) * 10f * amp
            )
            ImageMotionEffect.ORBIT -> Triple(1f, cos(activePhase) * 14f * amp, sin(activePhase) * 14f * amp)
            ImageMotionEffect.DRIFT -> Triple(1.04f, sin(activePhase) * 20f * amp, 0f)
        }
    }

    val aspectRatioValue = when (media.aspectPreset) {
        AspectRatioPreset.ORIGINAL -> null
        AspectRatioPreset.CUSTOM -> media.customAspectRatio.coerceIn(0.4f, 2.2f)
        else -> media.aspectPreset.ratio
    }

    val colorFilter = remember(
        media.brightness,
        media.contrast,
        media.saturation,
        media.tintMode,
        media.customTintColor,
        media.tintIntensity,
        media.invertColors
    ) {
        buildMediaColorFilter(media)
    }

    val contentScale = when (media.fitMode) {
        MediaFitMode.CONTAIN -> ContentScale.Fit
        MediaFitMode.COVER -> ContentScale.Crop
        MediaFitMode.FILL -> ContentScale.FillBounds
        MediaFitMode.ORIGINAL -> ContentScale.Inside
    }

    val haloModifier = if (layout.bgAmbientGlow && layout.bgGlowIntensity > 0f) {
        Modifier
    } else Modifier

    Box(
        modifier = modifier
            .fillMaxWidth(media.widthScale.coerceIn(0.2f, 1f))
            .then(
                if (aspectRatioValue != null) Modifier.aspectRatio(aspectRatioValue)
                else Modifier.aspectRatio(1f)
            ),
        contentAlignment = Alignment.Center
    ) {
        // Ambient background glow behind shaped media
        if (layout.bgAmbientGlow && layout.bgGlowIntensity > 0.02f) {
            val glowColor = Color(layout.frameBorderColor).copy(alpha = (layout.bgGlowIntensity * 0.55f).coerceIn(0f, 0.85f))
            val secGlow = Color(layout.frameBorderSecondaryColor).copy(alpha = (layout.bgGlowIntensity * 0.45f).coerceIn(0f, 0.85f))
            Box(
                modifier = Modifier
                    .fillMaxSize(1.06f)
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(layout.bgGlowRadiusDp.dp)
                        } else {
                            Modifier
                        }
                    )
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(glowColor, secGlow, Color.Transparent)
                        ),
                        shape = effectiveShape
                    )
            )
        }

        // Main clipped media surface
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(haloModifier)
                .clip(effectiveShape)
                .background(bgColor)
                .alpha(media.opacity.coerceIn(0.05f, 1f))
        ) {
            // Media content with transforms
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = animScale * (if (media.flipHorizontal) -1f else 1f)
                        scaleY = animScale * (if (media.flipVertical) -1f else 1f)
                        translationX = animTransX
                        translationY = animTransY
                        rotationZ = media.rotationDegrees
                    },
                contentAlignment = Alignment.Center
            ) {
                when (media.sourceType) {
                    MediaSourceType.BUILTIN_ART -> {
                        BuiltinArtContent(
                            artwork = media.builtinArtwork,
                            speed = if (isLowBatteryPaused && media.pauseMotionOnLowBattery) 0.1f else media.playbackSpeed,
                            contentScale = contentScale,
                            colorFilter = colorFilter
                        )
                    }
                    MediaSourceType.IMAGE -> {
                        if (!media.customUri.isNullOrBlank()) {
                            AsyncImage(
                                model = Uri.parse(media.customUri),
                                contentDescription = "Selected AOD Image",
                                contentScale = contentScale,
                                colorFilter = colorFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            BuiltinArtContent(
                                artwork = media.builtinArtwork,
                                speed = media.playbackSpeed,
                                contentScale = contentScale,
                                colorFilter = colorFilter
                            )
                        }
                    }
                    MediaSourceType.GIF -> {
                        if (!media.customUri.isNullOrBlank()) {
                            SpeedControllableGifPlayer(
                                uriString = media.customUri,
                                playbackSpeed = if (isLowBatteryPaused && media.pauseMotionOnLowBattery) 0f else media.playbackSpeed,
                                loopMode = media.loopMode,
                                contentScale = contentScale,
                                colorFilter = colorFilter,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            BuiltinArtContent(
                                artwork = BuiltinArtwork.PROCEDURAL_ECLIPSE,
                                speed = media.playbackSpeed,
                                contentScale = contentScale,
                                colorFilter = colorFilter
                            )
                        }
                    }
                    MediaSourceType.VIDEO_MP4 -> {
                        if (!media.customUri.isNullOrBlank()) {
                            AodVideoPlayer(
                                uriString = media.customUri,
                                playbackSpeed = if (isLowBatteryPaused && media.pauseMotionOnLowBattery) 0.25f else media.playbackSpeed,
                                loopMode = media.loopMode,
                                muteAudio = media.muteAudio,
                                volume = media.audioVolume,
                                fitMode = media.fitMode,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            BuiltinArtContent(
                                artwork = BuiltinArtwork.PROCEDURAL_WAVES,
                                speed = media.playbackSpeed,
                                contentScale = contentScale,
                                colorFilter = colorFilter
                            )
                        }
                    }
                }
            }

            // Blurred Corners & Edge Feathering Mask
            if (layout.blurredCornersEnabled && layout.cornerBlurIntensity > 0.01f) {
                BlurredCornersOverlay(
                    layout = layout,
                    fadeTargetColor = bgColor,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Optional Outer Rim Blur Halo inside/along border
            if (layout.blurredCornersEnabled && layout.outerHaloBlurDp > 1f) {
                val rimAlpha = (layout.cornerBlurIntensity * 0.65f).coerceIn(0f, 0.85f)
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                Modifier.blur((layout.outerHaloBlurDp * 0.45f).dp)
                            } else Modifier
                        )
                ) {
                    val outline = effectiveShape.createOutline(size, layoutDirection, this)
                    drawOutline(
                        outline = outline,
                        color = bgColor.copy(alpha = rimAlpha),
                        style = Stroke(width = layout.outerHaloBlurDp.dp.toPx())
                    )
                }
            }
        }

        // Media Frame Border Stroke
        if (layout.frameBorderEnabled && layout.frameBorderWidthDp > 0.2f) {
            MediaFrameBorderOverlay(
                layout = layout,
                shape = effectiveShape,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun BuiltinArtContent(
    artwork: BuiltinArtwork,
    speed: Float,
    contentScale: ContentScale,
    colorFilter: ColorFilter?
) {
    when (artwork) {
        BuiltinArtwork.NEBULA -> Image(
            painter = painterResource(id = R.drawable.img_aod_nebula_1797527203727),
            contentDescription = artwork.label,
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize()
        )
        BuiltinArtwork.CYBER_RING -> Image(
            painter = painterResource(id = R.drawable.img_aod_cyber_ring_1797527205271),
            contentDescription = artwork.label,
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize()
        )
        BuiltinArtwork.ZEN_MOON -> Image(
            painter = painterResource(id = R.drawable.img_aod_zen_moon_1797527204659),
            contentDescription = artwork.label,
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize()
        )
        BuiltinArtwork.PRISM_ORB -> Image(
            painter = painterResource(id = R.drawable.img_aod_prism_orb_1797527205546),
            contentDescription = artwork.label,
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = Modifier.fillMaxSize()
        )
        BuiltinArtwork.PROCEDURAL_ECLIPSE -> ProceduralEclipseCanvas(speed = speed)
        BuiltinArtwork.PROCEDURAL_WAVES -> ProceduralAuroraCanvas(speed = speed)
    }
}

@Composable
private fun ProceduralEclipseCanvas(speed: Float) {
    val transition = rememberInfiniteTransition(label = "eclipse")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween((8000f / speed.coerceIn(0.25f, 3f)).toInt().coerceAtLeast(1200), easing = LinearEasing)
        ),
        label = "eclipse_angle"
    )
    Canvas(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = min(size.width, size.height) * 0.34f
        val rad = Math.toRadians(angle.toDouble())
        val glowOffset = Offset(
            c.x + cos(rad).toFloat() * r * 0.14f,
            c.y + sin(rad).toFloat() * r * 0.14f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFFA78BFA), Color.Transparent),
                center = glowOffset,
                radius = r * 1.55f
            ),
            radius = r * 1.55f,
            center = glowOffset
        )
        drawCircle(
            color = Color.Black,
            radius = r * 0.88f,
            center = c
        )
        drawCircle(
            brush = Brush.sweepGradient(
                colors = listOf(Color(0xFF38BDF8), Color(0xFFF472B6), Color(0xFFA78BFA), Color(0xFF38BDF8)),
                center = c
            ),
            radius = r * 0.91f,
            center = c,
            style = Stroke(width = 4.dp.toPx())
        )
    }
}

@Composable
private fun ProceduralAuroraCanvas(speed: Float) {
    val transition = rememberInfiniteTransition(label = "aurora")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween((6500f / speed.coerceIn(0.25f, 3f)).toInt().coerceAtLeast(1200), easing = LinearEasing)
        ),
        label = "aurora_phase"
    )
    Canvas(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        val ribbons = 5
        for (i in 0 until ribbons) {
            val path = Path()
            val yBase = size.height * (0.28f + i * 0.11f)
            val amp = size.height * 0.08f
            path.moveTo(0f, yBase)
            val steps = 32
            for (s in 0..steps) {
                val x = (s / steps.toFloat()) * size.width
                val y = yBase + sin(phase + s * 0.35f + i * 0.8f) * amp
                path.lineTo(x, y)
            }
            val color = when (i % 3) {
                0 -> Color(0xFF38BDF8)
                1 -> Color(0xFFA78BFA)
                else -> Color(0xFF34D399)
            }
            drawPath(
                path = path,
                color = color.copy(alpha = 0.65f - i * 0.08f),
                style = Stroke(width = (6 - i * 0.6f).dp.toPx(), cap = StrokeCap.Round)
            )
        }
    }
}

@Suppress("DEPRECATION")
@Composable
fun SpeedControllableGifPlayer(
    uriString: String,
    playbackSpeed: Float,
    loopMode: LoopMode,
    contentScale: ContentScale,
    colorFilter: ColorFilter?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var movie by remember(uriString) { mutableStateOf<Movie?>(null) }
    var loadFailed by remember(uriString) { mutableStateOf(false) }
    var frameBitmap by remember(uriString) { mutableStateOf<ImageBitmap?>(null) }
    var elapsedMs by remember(uriString) { mutableLongStateOf(0L) }

    LaunchedEffect(uriString) {
        loadFailed = false
        val decoded = withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.openInputStream(Uri.parse(uriString))?.use { stream ->
                    val bytes = stream.readBytes()
                    Movie.decodeByteArray(bytes, 0, bytes.size)
                }
            }.getOrNull()
        }
        if (decoded != null && decoded.width() > 0 && decoded.height() > 0 && decoded.duration() > 0) {
            movie = decoded
        } else {
            loadFailed = true
        }
    }

    val activeMovie = movie
    if (activeMovie != null && !loadFailed) {
        LaunchedEffect(activeMovie, playbackSpeed, loopMode) {
            val w = activeMovie.width().coerceAtLeast(1)
            val h = activeMovie.height().coerceAtLeast(1)
            val dur = activeMovie.duration().coerceAtLeast(100)
            val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            val canvas = AndroidCanvas(bmp)
            var lastTick = System.nanoTime()
            var accMs = 0.0

            while (true) {
                val now = System.nanoTime()
                val deltaMs = (now - lastTick) / 1_000_000.0
                lastTick = now
                if (playbackSpeed > 0f) {
                    accMs += deltaMs * playbackSpeed.toDouble()
                }
                val timeInMovie = when (loopMode) {
                    LoopMode.INFINITE -> (accMs.toLong() % dur).toInt()
                    LoopMode.BOUNCE -> {
                        val cycle = dur * 2L
                        val pos = accMs.toLong() % cycle
                        if (pos < dur) pos.toInt() else (cycle - pos).toInt().coerceIn(0, dur - 1)
                    }
                    LoopMode.ONCE_FREEZE, LoopMode.ONCE_FADE -> accMs.toLong().coerceAtMost(dur.toLong()).toInt()
                }
                activeMovie.setTime(timeInMovie)
                bmp.eraseColor(android.graphics.Color.TRANSPARENT)
                activeMovie.draw(canvas, 0f, 0f)
                frameBitmap = bmp.asImageBitmap()
                elapsedMs = timeInMovie.toLong()
                if ((loopMode == LoopMode.ONCE_FREEZE || loopMode == LoopMode.ONCE_FADE) && accMs >= dur) {
                    break
                }
                delay(24L)
            }
        }

        val fadeAlpha = if (loopMode == LoopMode.ONCE_FADE && activeMovie.duration() > 0 && elapsedMs >= activeMovie.duration()) 0f else 1f
        frameBitmap?.let { img ->
            Image(
                bitmap = img,
                contentDescription = "Animated GIF",
                contentScale = contentScale,
                colorFilter = colorFilter,
                modifier = modifier.alpha(fadeAlpha)
            )
        }
    } else {
        // Fallback to Coil GifDecoder / ImageDecoderDecoder
        val gifLoader = remember(context) {
            ImageLoader.Builder(context)
                .components {
                    if (Build.VERSION.SDK_INT >= 28) add(ImageDecoderDecoder.Factory())
                    else add(GifDecoder.Factory())
                }
                .build()
        }
        AsyncImage(
            model = ImageRequest.Builder(context).data(Uri.parse(uriString)).build(),
            imageLoader = gifLoader,
            contentDescription = "Animated GIF",
            contentScale = contentScale,
            colorFilter = colorFilter,
            modifier = modifier
        )
    }
}

@OptIn(UnstableApi::class)
@Composable
fun AodVideoPlayer(
    uriString: String,
    playbackSpeed: Float,
    loopMode: LoopMode,
    muteAudio: Boolean,
    volume: Float,
    fitMode: MediaFitMode,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exoPlayer = remember(uriString) {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(Uri.parse(uriString)))
            prepare()
            playWhenReady = true
        }
    }

    LaunchedEffect(playbackSpeed, loopMode, muteAudio, volume) {
        exoPlayer.playbackParameters = PlaybackParameters(playbackSpeed.coerceIn(0.25f, 3f))
        exoPlayer.repeatMode = when (loopMode) {
            LoopMode.INFINITE, LoopMode.BOUNCE -> Player.REPEAT_MODE_ONE
            LoopMode.ONCE_FREEZE, LoopMode.ONCE_FADE -> Player.REPEAT_MODE_OFF
        }
        exoPlayer.volume = if (muteAudio) 0f else volume.coerceIn(0f, 1f)
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            exoPlayer.release()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            val view = LayoutInflater.from(ctx).inflate(R.layout.aod_texture_player_view, null) as PlayerView
            view.player = exoPlayer
            view.resizeMode = when (fitMode) {
                MediaFitMode.CONTAIN, MediaFitMode.ORIGINAL -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                MediaFitMode.COVER -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                MediaFitMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
            }
            view
        },
        update = { playerView ->
            playerView.resizeMode = when (fitMode) {
                MediaFitMode.CONTAIN, MediaFitMode.ORIGINAL -> AspectRatioFrameLayout.RESIZE_MODE_FIT
                MediaFitMode.COVER -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
                MediaFitMode.FILL -> AspectRatioFrameLayout.RESIZE_MODE_FILL
            }
        }
    )
}

@Composable
private fun BlurredCornersOverlay(
    layout: LayoutShapeConfig,
    fadeTargetColor: Color,
    modifier: Modifier = Modifier
) {
    val intensity = layout.cornerBlurIntensity.coerceIn(0f, 1f)
    val spreadFactor = when (layout.cornerBlurFalloff) {
        CornerBlurFalloff.TIGHT -> 0.55f
        CornerBlurFalloff.SMOOTH -> 0.80f
        CornerBlurFalloff.WIDE -> 1.10f
        CornerBlurFalloff.ULTRA_SOFT -> 1.45f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cornerRadius = min(w, h) * (0.34f + 0.36f * intensity) * spreadFactor

        // 4 Corner radial soft-blur vignettes
        val corners = listOf(
            Offset(0f, 0f),
            Offset(w, 0f),
            Offset(0f, h),
            Offset(w, h)
        )
        val cornerAlpha = (0.55f + 0.45f * intensity).coerceIn(0f, 1f)
        corners.forEach { corner ->
            drawCircle(
                brush = Brush.radialGradient(
                    0f to fadeTargetColor.copy(alpha = cornerAlpha),
                    0.45f to fadeTargetColor.copy(alpha = cornerAlpha * 0.65f),
                    1f to Color.Transparent,
                    center = corner,
                    radius = cornerRadius.coerceAtLeast(1f)
                ),
                radius = cornerRadius.coerceAtLeast(1f),
                center = corner
            )
        }

        // Top edge feather
        val topDepth = h * (0.28f * layout.edgeBlurTop * intensity * spreadFactor).coerceIn(0f, 0.48f)
        if (topDepth > 2f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(fadeTargetColor.copy(alpha = 0.95f * intensity), Color.Transparent),
                    startY = 0f,
                    endY = topDepth
                ),
                size = Size(w, topDepth)
            )
        }

        // Bottom edge feather
        val botDepth = h * (0.28f * layout.edgeBlurBottom * intensity * spreadFactor).coerceIn(0f, 0.48f)
        if (botDepth > 2f) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, fadeTargetColor.copy(alpha = 0.95f * intensity)),
                    startY = h - botDepth,
                    endY = h
                ),
                topLeft = Offset(0f, h - botDepth),
                size = Size(w, botDepth)
            )
        }

        // Left edge feather
        val leftDepth = w * (0.28f * layout.edgeBlurLeft * intensity * spreadFactor).coerceIn(0f, 0.48f)
        if (leftDepth > 2f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(fadeTargetColor.copy(alpha = 0.95f * intensity), Color.Transparent),
                    startX = 0f,
                    endX = leftDepth
                ),
                size = Size(leftDepth, h)
            )
        }

        // Right edge feather
        val rightDepth = w * (0.28f * layout.edgeBlurRight * intensity * spreadFactor).coerceIn(0f, 0.48f)
        if (rightDepth > 2f) {
            drawRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, fadeTargetColor.copy(alpha = 0.95f * intensity)),
                    startX = w - rightDepth,
                    endX = w
                ),
                topLeft = Offset(w - rightDepth, 0f),
                size = Size(rightDepth, h)
            )
        }
    }
}

@Composable
private fun MediaFrameBorderOverlay(
    layout: LayoutShapeConfig,
    shape: Shape,
    modifier: Modifier = Modifier
) {
    val primary = Color(layout.frameBorderColor).copy(alpha = layout.frameBorderOpacity)
    val secondary = Color(layout.frameBorderSecondaryColor).copy(alpha = layout.frameBorderOpacity)

    Canvas(modifier = modifier) {
        val strokePx = layout.frameBorderWidthDp.dp.toPx()
        val outline = shape.createOutline(size, layoutDirection, this)
        when (layout.frameBorderStyle) {
            FrameBorderStyle.SOLID -> drawOutline(outline, color = primary, style = Stroke(width = strokePx))
            FrameBorderStyle.DASHED -> drawOutline(
                outline,
                color = primary,
                style = Stroke(width = strokePx, pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f)))
            )
            FrameBorderStyle.DOTTED -> drawOutline(
                outline,
                color = primary,
                style = Stroke(
                    width = strokePx,
                    cap = StrokeCap.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 14f))
                )
            )
            FrameBorderStyle.DOUBLE -> {
                drawOutline(outline, color = primary, style = Stroke(width = strokePx))
                drawOutline(outline, color = secondary, style = Stroke(width = (strokePx * 0.45f).coerceAtLeast(1f)))
            }
            FrameBorderStyle.NEON_GLOW -> {
                drawOutline(outline, color = primary.copy(alpha = primary.alpha * 0.35f), style = Stroke(width = strokePx * 3.2f))
                drawOutline(outline, color = Color.White.copy(alpha = 0.9f * layout.frameBorderOpacity), style = Stroke(width = strokePx * 0.65f))
            }
            FrameBorderStyle.GRADIENT -> {
                drawOutline(
                    outline = outline,
                    brush = Brush.linearGradient(listOf(primary, secondary, primary)),
                    style = Stroke(width = strokePx)
                )
            }
        }
    }
}

fun buildMediaShape(layout: LayoutShapeConfig): Shape {
    val tl = layout.topLeftCornerDp.coerceAtLeast(0f)
    val tr = if (layout.uniformCorners) tl else layout.topRightCornerDp.coerceAtLeast(0f)
    val br = if (layout.uniformCorners) tl else layout.bottomRightCornerDp.coerceAtLeast(0f)
    val bl = if (layout.uniformCorners) tl else layout.bottomLeftCornerDp.coerceAtLeast(0f)

    return when (layout.shapePreset) {
        MediaShapePreset.RECTANGLE -> RoundedCornerShape(0.dp)
        MediaShapePreset.CIRCLE -> CircleShape
        MediaShapePreset.PILL -> RoundedCornerShape(percent = 50)
        MediaShapePreset.SQUIRCLE -> GenericShape { size, _ ->
            val w = size.width
            val h = size.height
            val n = 2.8f
            val steps = 72
            for (i in 0..steps) {
                val t = (i / steps.toFloat()) * (2f * PI.toFloat())
                val cosT = cos(t)
                val sinT = sin(t)
                val x = w / 2f + (w / 2f) * (abs(cosT).pow(2f / n)) * (if (cosT >= 0) 1f else -1f)
                val y = h / 2f + (h / 2f) * (abs(sinT).pow(2f / n)) * (if (sinT >= 0) 1f else -1f)
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        MediaShapePreset.DIAMOND -> GenericShape { size, _ ->
            moveTo(size.width / 2f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(size.width / 2f, size.height)
            lineTo(0f, size.height / 2f)
            close()
        }
        MediaShapePreset.HEXAGON -> polygonShape(6, -90f)
        MediaShapePreset.OCTAGON -> polygonShape(8, -67.5f)
        MediaShapePreset.ARCH -> RoundedCornerShape(
            topStart = CornerSize(50),
            topEnd = CornerSize(50),
            bottomEnd = CornerSize(br.dp),
            bottomStart = CornerSize(bl.dp)
        )
        MediaShapePreset.LEAF -> RoundedCornerShape(
            topStart = CornerSize(48),
            topEnd = CornerSize(10.dp),
            bottomEnd = CornerSize(48),
            bottomStart = CornerSize(10.dp)
        )
        MediaShapePreset.STARBURST -> GenericShape { size, _ ->
            val cx = size.width / 2f
            val cy = size.height / 2f
            val rx = cx
            val ry = cy
            val lobes = 12
            val steps = 96
            for (i in 0..steps) {
                val a = (i / steps.toFloat()) * (2f * PI.toFloat())
                val mod = 0.88f + 0.12f * cos(a * lobes)
                val x = cx + cos(a) * rx * mod
                val y = cy + sin(a) * ry * mod
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        MediaShapePreset.ROUNDED, MediaShapePreset.CUSTOM -> {
            when (layout.cornerStyle) {
                CornerStyle.ROUNDED -> RoundedCornerShape(tl.dp, tr.dp, br.dp, bl.dp)
                CornerStyle.CUT -> CutCornerShape(tl.dp, tr.dp, br.dp, bl.dp)
                CornerStyle.CONCAVE -> ConcaveCornerShape(tl, tr, br, bl)
            }
        }
    }
}

private fun polygonShape(sides: Int, startAngleDeg: Float): Shape = GenericShape { size, _ ->
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = cx
    val ry = cy
    for (i in 0 until sides) {
        val a = Math.toRadians((startAngleDeg + i * (360f / sides)).toDouble())
        val x = cx + cos(a).toFloat() * rx
        val y = cy + sin(a).toFloat() * ry
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

private class ConcaveCornerShape(
    private val tlDp: Float,
    private val trDp: Float,
    private val brDp: Float,
    private val blDp: Float
) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): androidx.compose.ui.graphics.Outline {
        val w = size.width
        val h = size.height
        val maxR = min(w, h) / 2f
        val tl = with(density) { tlDp.dp.toPx() }.coerceAtMost(maxR)
        val tr = with(density) { trDp.dp.toPx() }.coerceAtMost(maxR)
        val br = with(density) { brDp.dp.toPx() }.coerceAtMost(maxR)
        val bl = with(density) { blDp.dp.toPx() }.coerceAtMost(maxR)

        val path = Path().apply {
            moveTo(tl, 0f)
            lineTo(w - tr, 0f)
            if (tr > 0f) quadraticTo(w - tr, tr, w, tr) else lineTo(w, 0f)
            lineTo(w, h - br)
            if (br > 0f) quadraticTo(w - br, h - br, w - br, h) else lineTo(w, h)
            lineTo(bl, h)
            if (bl > 0f) quadraticTo(bl, h - bl, 0f, h - bl) else lineTo(0f, h)
            lineTo(0f, tl)
            if (tl > 0f) quadraticTo(tl, tl, tl, 0f) else lineTo(0f, 0f)
            close()
        }
        return androidx.compose.ui.graphics.Outline.Generic(path)
    }
}

private fun buildMediaColorFilter(media: MediaConfig): ColorFilter? {
    val cm = ColorMatrix()

    // Saturation
    val satMatrix = ColorMatrix().apply { setToSaturation(media.saturation.coerceIn(0f, 2f)) }
    cm.timesAssign(satMatrix)

    // Contrast & Brightness
    val c = media.contrast.coerceIn(0.4f, 2.2f)
    val b = (media.brightness.coerceIn(0.1f, 1.3f) - 1f) * 255f
    val t = (1f - c) * 128f + b
    cm.timesAssign(
        ColorMatrix(
            floatArrayOf(
                c, 0f, 0f, 0f, t,
                0f, c, 0f, 0f, t,
                0f, 0f, c, 0f, t,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    // Invert
    if (media.invertColors) {
        cm.timesAssign(
            ColorMatrix(
                floatArrayOf(
                    -1f, 0f, 0f, 0f, 255f,
                    0f, -1f, 0f, 0f, 255f,
                    0f, 0f, -1f, 0f, 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    // Tint preset
    if (media.tintMode != ColorTintMode.NONE && media.tintIntensity > 0.01f) {
        val tintColor = when (media.tintMode) {
            ColorTintMode.SEPIA -> Color(0xFFD97706)
            ColorTintMode.CYANOTYPE -> Color(0xFF06B6D4)
            ColorTintMode.CRIMSON -> Color(0xFFEF4444)
            ColorTintMode.EMERALD -> Color(0xFF10B981)
            ColorTintMode.AMBER -> Color(0xFFF59E0B)
            ColorTintMode.VIOLET -> Color(0xFF8B5CF6)
            ColorTintMode.CUSTOM -> Color(media.customTintColor)
            ColorTintMode.NONE -> Color.Transparent
        }
        val k = media.tintIntensity.coerceIn(0f, 1f)
        val inv = 1f - k * 0.55f
        cm.timesAssign(
            ColorMatrix(
                floatArrayOf(
                    inv, 0f, 0f, 0f, tintColor.red * 255f * k * 0.55f,
                    0f, inv, 0f, 0f, tintColor.green * 255f * k * 0.55f,
                    0f, 0f, inv, 0f, tintColor.blue * 255f * k * 0.55f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

    return ColorFilter.colorMatrix(cm)
}
