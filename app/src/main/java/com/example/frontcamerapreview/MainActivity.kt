package com.example.frontcamerapreview

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.OrientationEventListener
import android.view.Surface
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.content.ContextCompat
import com.example.frontcamerapreview.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var isMirrorPreviewEnabled = false
    private val assumeFrontPreviewMirroredByDefault = true
    private var previewUseCase: Preview? = null
    private val orientationEventListener by lazy {
        object : OrientationEventListener(this) {
            override fun onOrientationChanged(orientation: Int) {
                if (orientation == OrientationEventListener.ORIENTATION_UNKNOWN) {
                    return
                }
                updatePreviewRotation()
            }
        }
    }

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                binding.toggleMirrorButton.isEnabled = true
                startCamera()
            } else {
                showPermissionDeniedState()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toggleMirrorButton.setOnClickListener {
            isMirrorPreviewEnabled = !isMirrorPreviewEnabled
            applyMirrorMode()
        }

        applyMirrorMode()
        binding.toggleMirrorButton.isEnabled = false

        if (hasCameraPermission()) {
            binding.toggleMirrorButton.isEnabled = true
            startCamera()
        } else {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    override fun onStart() {
        super.onStart()
        if (orientationEventListener.canDetectOrientation()) {
            orientationEventListener.enable()
        }
    }

    override fun onStop() {
        orientationEventListener.disable()
        super.onStop()
    }

    private fun hasCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun startCamera() {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(this)
        cameraProviderFuture.addListener(
            {
                runCatching {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder()
                        .setTargetRotation(currentDisplayRotation())
                        .build()
                        .also { preview ->
                            preview.setSurfaceProvider(binding.previewView.surfaceProvider)
                        }
                    previewUseCase = preview

                    val cameraSelector = CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_FRONT)
                        .build()

                    if (!cameraProvider.hasCamera(cameraSelector)) {
                        error("Front camera is not available on this device.")
                    }

                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview
                    )
                    updatePreviewRotation()
                }.onFailure {
                    Toast.makeText(
                        this,
                        getString(R.string.camera_start_failed),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            ContextCompat.getMainExecutor(this)
        )
    }

    private fun updatePreviewRotation() {
        previewUseCase?.targetRotation = currentDisplayRotation()
    }

    private fun currentDisplayRotation(): Int {
        return binding.previewView.display?.rotation ?: Surface.ROTATION_0
    }

    private fun applyMirrorMode() {
        // Different vendors may default the front preview to mirrored or non-mirrored.
        // PreviewView does not expose a reliable cross-device "is mirrored now" flag,
        // so we separate the device-default assumption from the user-selected target state.
        // By default this sample corrects the common selfie behavior (mirrored preview)
        // into a non-mirrored preview by flipping the view with scaleX = -1f.
        val shouldFlipPreviewView = if (isMirrorPreviewEnabled) {
            !assumeFrontPreviewMirroredByDefault
        } else {
            assumeFrontPreviewMirroredByDefault
        }

        binding.previewView.scaleX = if (shouldFlipPreviewView) -1f else 1f
        binding.statusText.text = if (isMirrorPreviewEnabled) {
            getString(R.string.status_mirrored)
        } else {
            getString(R.string.status_non_mirrored)
        }
        binding.toggleMirrorButton.contentDescription = if (isMirrorPreviewEnabled) {
            getString(R.string.action_switch_to_non_mirror)
        } else {
            getString(R.string.action_switch_to_mirror)
        }
    }

    private fun showPermissionDeniedState() {
        binding.toggleMirrorButton.isEnabled = false
        Toast.makeText(
            this,
            getString(R.string.permission_denied_message),
            Toast.LENGTH_LONG
        ).show()
    }
}