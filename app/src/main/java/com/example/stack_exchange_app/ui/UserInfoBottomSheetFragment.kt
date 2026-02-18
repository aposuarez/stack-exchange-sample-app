package com.example.stack_exchange_app.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import com.bumptech.glide.Glide
import com.example.stack_exchange_app.R
import com.example.stack_exchange_app.databinding.FragmentUserInfoBinding
import com.example.stack_exchange_app.model.User
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class UserDetailsBottomSheet : BottomSheetDialogFragment() {

    private var _binding: FragmentUserInfoBinding? = null
    private val binding get() = _binding!!
    private var user: User? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUserInfoBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        user = arguments?.getParcelable(ARG_USER)

        user?.let {
            binding.ivBack.setOnClickListener {
                dismiss()
            }

            it.profile_image?.let { url ->
                Glide.with(this)
                    .load(url)
                    .into(binding.ivAvatar)
            }

            binding.tvUserName.text = getString(R.string.lbl_user_name, it.display_name)
            binding.tvReputation.text = getString(R.string.lbl_reputation, it.reputation.toString())
            binding.tvLocation.text = getString(R.string.lbl_location, it.location)

            val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            val dateTime = Date(it.creation_date.toLong() * 1000)
            binding.tvCreationDate.text = getString(R.string.lbl_creation_date, formatter.format(dateTime))
        }
    }

    override fun onStart() {
        super.onStart()
        //TODO: Create custom theme or style instead.
        val dialog = dialog
        if (dialog != null) {
            val bottomSheet = dialog.findViewById<FrameLayout>(com.google.android.material.R.id.design_bottom_sheet)
            if (bottomSheet != null) {
                val layoutParams = bottomSheet.layoutParams
                layoutParams.height = ViewGroup.LayoutParams.MATCH_PARENT
                bottomSheet.layoutParams = layoutParams

                val behavior = BottomSheetBehavior.from(bottomSheet)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED

                behavior.isDraggable = true

                behavior.skipCollapsed = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "UserDetailsBottomSheet"
        private const val ARG_USER = "user_arg"

        // Factory method to create a new instance and pass the user object
        fun newInstance(user: User): UserDetailsBottomSheet {
            val args = Bundle().apply {
                putParcelable(ARG_USER, user)
            }
            return UserDetailsBottomSheet().apply {
                arguments = args
            }
        }
    }
}
