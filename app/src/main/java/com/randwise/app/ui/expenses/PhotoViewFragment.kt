package com.randwise.app.ui.expenses

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.navArgs
import com.bumptech.glide.Glide
import com.randwise.app.databinding.FragmentPhotoViewBinding
import java.io.File

/**
 * Full-screen receipt photo viewer.
 * Receives the photo path via Safe Args navigation.
 * Author: RandWise
 */
class PhotoViewFragment : Fragment() {

    private var _binding: FragmentPhotoViewBinding? = null
    private val binding get() = _binding!!
    private val args: PhotoViewFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPhotoViewBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val path = args.photoPath
        val source: Any = if (path.startsWith("content://")) Uri.parse(path) else File(path)
        Glide.with(this).load(source).into(binding.ivFullPhoto)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
