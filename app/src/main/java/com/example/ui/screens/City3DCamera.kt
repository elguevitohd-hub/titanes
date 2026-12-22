package com.example.ui.screens

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Lightweight, allocation-free 3D perspective camera for the compact open-world city.
 * World coordinates: X = East, Y = South, Z = Up (altitude above street level).
 * yaw = 0 looks North (-Y) along the city avenues.
 */
class City3DCamera {
    var camX = 0f
        private set
    var camY = 0f
        private set
    var camZ = 0f
        private set

    private var fx = 0f
    private var fy = -1f
    private var fz = 0f

    private var rx = 1f
    private var ry = 0f
    private var rz = 0f

    private var ux = 0f
    private var uy = 0f
    private var uz = 1f

    var viewW = 1f
        private set
    var viewH = 1f
        private set
    var focal = 1f
        private set
    var nearPlane = 24f

    var horizonY = 0f
        private set

    fun configure(
        targetX: Float,
        targetY: Float,
        targetZ: Float,
        yawRad: Float,
        pitchRad: Float,
        distance: Float,
        width: Float,
        height: Float
    ) {
        viewW = width.coerceAtLeast(1f)
        viewH = height.coerceAtLeast(1f)
        focal = minOf(viewW, viewH) * 1.12f

        // Direction along the ground the camera is looking (yaw=0 -> North = (0, -1))
        val lookGroundX = sin(yawRad)
        val lookGroundY = -cos(yawRad)

        val horizDist = distance * cos(pitchRad)
        val vertDist = distance * sin(pitchRad)

        camX = targetX - lookGroundX * horizDist
        camY = targetY - lookGroundY * horizDist
        camZ = targetZ + vertDist

        // Forward unit vector pointing from camera to target
        val rawFx = targetX - camX
        val rawFy = targetY - camY
        val rawFz = targetZ - camZ
        val fLen = sqrt(rawFx * rawFx + rawFy * rawFy + rawFz * rawFz).coerceAtLeast(0.001f)
        fx = rawFx / fLen
        fy = rawFy / fLen
        fz = rawFz / fLen

        // Right vector = normalize(forward x worldUp(0, 0, 1)) = (fy, -fx, 0)
        // Wait: in screen space X-east, Y-south, Z-up:
        // When looking North (0, -1, 0), East is (+1, 0, 0)!
        // forward x (0, 0, 1) = (fy*1 - 0, 0 - fx*1, 0) = (fy, -fx, 0) -> (-1, 0, 0) which is West!
        // So right = normalize(worldUp x forward)? No, (1, 0, 0) = (-fy, fx, 0)!
        val rRawX = -fy
        val rRawY = fx
        val rLen = sqrt(rRawX * rRawX + rRawY * rRawY).coerceAtLeast(0.001f)
        rx = rRawX / rLen
        ry = rRawY / rLen
        rz = 0f

        // Up vector = forward x right (so looking North (0,-1,0) x East (1,0,0) = (0, 0, +1) -> Z Up!)
        ux = fy * rz - fz * ry
        uy = fz * rx - fx * rz
        uz = fx * ry - fy * rx

        // Horizon sits above vertical center naturally based on camera pitch
        horizonY = viewH * 0.54f - (fz / cos(pitchRad).coerceAtLeast(0.1f)) * (-0.0f)
    }

    /**
     * Computes exact screen Y where a horizontal ray at infinity (dz=0) hits the screen.
     */
    fun computeSkyHorizonY(): Float {
        // Horizontal ray along ground forward: (lookGroundX, lookGroundY, 0)
        val hLen = sqrt(fx * fx + fy * fy).coerceAtLeast(0.001f)
        val hdx = fx / hLen
        val hdy = fy / hLen
        val cz = hdx * fx + hdy * fy
        val cy = hdx * ux + hdy * uy
        return if (cz > 0.01f) viewH * 0.54f - (cy / cz) * focal else viewH * 0.25f
    }

    fun depthOf(wx: Float, wy: Float, wz: Float): Float {
        val dx = wx - camX
        val dy = wy - camY
        val dz = wz - camZ
        return dx * fx + dy * fy + dz * fz
    }

    fun project(wx: Float, wy: Float, wz: Float, out: ProjectedPoint): Boolean {
        val dx = wx - camX
        val dy = wy - camY
        val dz = wz - camZ
        val cz = dx * fx + dy * fy + dz * fz
        if (cz <= nearPlane) {
            out.depth = cz
            return false
        }
        val cx = dx * rx + dy * ry + dz * rz
        val cy = dx * ux + dy * uy + dz * uz
        val inv = focal / cz
        out.x = viewW * 0.5f + cx * inv
        out.y = viewH * 0.54f - cy * inv
        out.depth = cz
        return true
    }

    /**
     * Same as project, but clamps depth to nearPlane so large ground polygons never flip behind camera.
     */
    fun projectClamped(wx: Float, wy: Float, wz: Float, out: ProjectedPoint) {
        val dx = wx - camX
        val dy = wy - camY
        val dz = wz - camZ
        val rawCz = dx * fx + dy * fy + dz * fz
        val cz = rawCz.coerceAtLeast(nearPlane)
        val cx = dx * rx + dy * ry + dz * rz
        val cy = dx * ux + dy * uy + dz * uz
        val inv = focal / cz
        out.x = viewW * 0.5f + cx * inv
        out.y = viewH * 0.54f - cy * inv
        out.depth = rawCz
    }

    fun screenScaleAt(depth: Float): Float = focal / depth.coerceAtLeast(nearPlane)
}

class ProjectedPoint(
    var x: Float = 0f,
    var y: Float = 0f,
    var depth: Float = 0f
)
