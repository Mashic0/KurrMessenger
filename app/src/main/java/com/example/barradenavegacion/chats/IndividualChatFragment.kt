package com.example.barradenavegacion.chats

import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.barradenavegacion.R
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.auth.FirebaseAuth
import de.hdodenhof.circleimageview.CircleImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class IndividualChatFragment : Fragment() {

    private val viewModel: IndividualChatViewModel by viewModels()

    private lateinit var adapter: ChatAdapter
    private lateinit var rvMessages: RecyclerView
    private lateinit var etMessage: TextInputEditText
    private lateinit var tilMessage: TextInputLayout
    private lateinit var btnSendMessage: Button
    private lateinit var toolbar: Toolbar
    private lateinit var imgProfile: CircleImageView
    private lateinit var tvNameProfile: TextView
    private lateinit var tvStatus: TextView

    private var selectedImageUri: Uri? = null

    companion object {
        private const val ARG_CHAT_ID = "chatId"
        private const val ARG_OTHER_UID = "otherUid"
        private const val ARG_OTHER_USERNAME = "otherUserName"

        fun newInstance(
            chatId: String,
            otherUid: String,
            otherUserName: String
        ): IndividualChatFragment {
            return IndividualChatFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_CHAT_ID, chatId)
                    putString(ARG_OTHER_UID, otherUid)
                    putString(ARG_OTHER_USERNAME, otherUserName)
                }
            }
        }
    }

    private val chatId: String by lazy {
        requireArguments().getString(ARG_CHAT_ID)
            ?: error("chatId es obligatorio")
    }

    private val otherUid: String by lazy {
        requireArguments().getString(ARG_OTHER_UID)
            ?: error("otherUid es obligatorio")
    }

    private val otherUserName: String by lazy {
        requireArguments().getString(ARG_OTHER_USERNAME, "Usuario")
    }

    private val myUid: String by lazy {
        FirebaseAuth.getInstance().uid
            ?: error("Usuario no autenticado")
    }

    private val pickImage =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            uri?.let {
                viewModel.sendImageMessage(chatId, myUid, otherUid, it)
            }
        }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_individual_chat, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initViews(view)
        setupToolbar()
        setupRecyclerView()
        observeMessages()
        observeUserStatus()
        setupListeners()

        viewModel.loadMessages(chatId)
        viewModel.loadUserInfo(otherUid)
        viewModel.listenToUserStatus(otherUid)

        setupKeyboardHandling()
    }

    private fun initViews(view: View) {
        rvMessages = view.findViewById(R.id.rvMessages)
        etMessage = view.findViewById(R.id.etMessage)
        btnSendMessage = view.findViewById(R.id.btnSendMessage)
        toolbar = view.findViewById(R.id.userChatAppBar)
        imgProfile = view.findViewById(R.id.imgProfile)
        tvNameProfile = view.findViewById(R.id.tvNameProfile)
        tvStatus = view.findViewById(R.id.tvStatus)
        tilMessage = view.findViewById(R.id.tilMessage)
    }

    private fun setupToolbar() {
        toolbar.setNavigationOnClickListener {
            parentFragmentManager.popBackStack()
        }
        tvNameProfile.text = otherUserName
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter(myUid)
        rvMessages.adapter = adapter
        rvMessages.layoutManager = LinearLayoutManager(requireContext()).apply {
            stackFromEnd = true
        }
    }

    private fun observeMessages() {
        viewModel.messages.observe(viewLifecycleOwner) { messages ->
            adapter.submitList(messages)
            if (messages.isNotEmpty()) {
                rvMessages.scrollToPosition(messages.size - 1)
            }
        }
    }

    private fun observeUserStatus() {
        viewModel.userStatus.observe(viewLifecycleOwner) { isOnline ->
            tvStatus.text = if (isOnline) "En línea" else "Desconectado"
            tvStatus.setTextColor(
                if (isOnline)
                    resources.getColor(android.R.color.holo_green_dark, null)
                else
                    resources.getColor(android.R.color.darker_gray, null)
            )
        }

        viewModel.userInfo.observe(viewLifecycleOwner) { user ->
            if (user.urlPhoto.isNotEmpty()) {
                Glide.with(this)
                    .load(user.urlPhoto)
                    .into(imgProfile)
            }
        }
    }

    private fun setupListeners() {
        btnSendMessage.setOnClickListener {
            val text = etMessage.text.toString().trim()
            if (text.isNotBlank()) {
                viewModel.sendMessage(chatId, myUid, otherUid, text)
                etMessage.text!!.clear()
            }
        }

        tilMessage.setEndIconOnClickListener  {
            pickImage.launch("image/*")
        }

        viewModel.markMessagesAsRead(chatId, myUid)

    }

    override fun onResume() {
        super.onResume()
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottom_navigation)
            ?.visibility = View.GONE
        viewModel.setUserOnline(true)
    }

    override fun onPause() {
        super.onPause()
        viewModel.setUserOnline(false)
    }

    override fun onStop() {
        super.onStop()
        requireActivity()
            .findViewById<BottomNavigationView>(R.id.bottom_navigation)
            ?.visibility = View.VISIBLE
    }

    private fun setupKeyboardHandling() {
        val messageBar = requireView().findViewById<View>(R.id.messageBar)

        ViewCompat.setOnApplyWindowInsetsListener(
            requireActivity().window.decorView
        ) { _, insets ->

            val imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime())
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            val keyboardHeight =
                if (imeInsets.bottom > 0) imeInsets.bottom else 0

            messageBar.translationY = -keyboardHeight.toFloat()

            rvMessages.updatePadding(
                bottom = keyboardHeight + messageBar.height
            )

            rvMessages.post {
                if (adapter.itemCount > 0) {
                    rvMessages.scrollToPosition(adapter.itemCount - 1)
                }
            }

            insets
        }

        requireActivity().window.decorView.requestApplyInsets()
    }

}
