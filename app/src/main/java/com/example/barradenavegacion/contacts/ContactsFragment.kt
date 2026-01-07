package com.example.barradenavegacion.contacts

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.barradenavegacion.R
import com.example.barradenavegacion.chats.IndividualChatFragment
import com.example.barradenavegacion.databinding.FragmentContactsBinding
import com.google.firebase.auth.FirebaseAuth

class ContactsFragment : Fragment() {

    private var _binding: FragmentContactsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: ContactsViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentContactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        observeContacts()
        viewModel.loadContacts()
    }

    private fun setupRecycler() {
        binding.rvContacts.layoutManager = LinearLayoutManager(requireContext())
    }

    private fun observeContacts() {
        viewModel.contacts.observe(viewLifecycleOwner) { list ->
            viewModel.contactsUids.observe(viewLifecycleOwner) { uids ->
                binding.rvContacts.adapter = ContactAdapter(list, uids) { user, uid ->
                    startOrOpenChat(uid, "${user.firstName} ${user.lastName}")
                }
            }
        }
    }

    private fun startOrOpenChat(otherUid: String, otherUserName: String) {
        val myUid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        viewModel.getOrCreateChat(myUid, otherUid) { chatId ->
            val fragment = IndividualChatFragment().apply {
                arguments = Bundle().apply {
                    putString("chatId", chatId)
                    putString("otherUid", otherUid)
                    putString("otherUserName", otherUserName)
                }
            }

            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}