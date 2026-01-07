package com.example.barradenavegacion.chats

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.barradenavegacion.LoginActivity
import com.example.barradenavegacion.R
import com.google.firebase.auth.FirebaseAuth

class ChatsFragment : Fragment() {

    private lateinit var recyclerView: RecyclerView
    private val viewModel: ChatsViewModel by viewModels()

    private val myUid: String?
        get() = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_chats, container, false)
        recyclerView = view.findViewById(R.id.rvChats)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val uid = myUid ?: return

        setupRecycler()
        observeChats(uid)
        viewModel.loadChats(uid)
    }

    private fun setupRecycler() {
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun observeChats(myUid: String) {
        viewModel.chats.observe(viewLifecycleOwner) { list ->
            recyclerView.adapter = ChatsAdapter(list) { chat ->

                val otherUid = chat.participants.firstOrNull { it != myUid }
                    ?: return@ChatsAdapter

                openIndividualChat(
                    chatId = chat.chatId,
                    otherUid = otherUid,
                    otherUserName = chat.otherUserName
                )
            }
        }
    }

    private fun openIndividualChat(
        chatId: String,
        otherUid: String,
        otherUserName: String
    ) {
        val fragment = IndividualChatFragment.newInstance(
            chatId = chatId,
            otherUid = otherUid,
            otherUserName = otherUserName
        )

        requireActivity().supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }
}
