package ru.rsue.android.fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import ru.rsue.android.dto.Post
import ru.rsue.android.R
import ru.rsue.android.databinding.FragmentPostDetailBinding
import ru.rsue.android.viewmodel.PostViewModel
import ru.rsue.android.util.FormatUtils

class PostDetailFragment : Fragment() {
    private var _binding: FragmentPostDetailBinding? = null
    private val binding get() = _binding!!
    private val viewModel: PostViewModel by activityViewModels()
    private var currentPost: Post? = null
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPostDetailBinding.inflate(inflater, container, false)
        return binding.root
    }
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val postId = arguments?.getLong("postId") ?: 0L

        viewModel.data.observe(viewLifecycleOwner) { posts ->
            currentPost = posts.find { it.id == postId }
            currentPost?.let { bindPost(it) }
        }
        setupClickListeners()
    }
    private fun bindPost(post: Post) {
        binding.apply {
            author.text = post.author
            published.text = post.published
            content.text = post.content
            like.isChecked = post.likedByMe
            like.text = FormatUtils.formatCount(post.likes)
            share.text = FormatUtils.formatCount(post.shares)
            views.text = FormatUtils.formatCount(post.views)
        }
    }
    private fun setupClickListeners() {
        binding.apply {
            like.setOnClickListener {
                currentPost?.let { post ->
                    viewModel.likeById(post.id)
                }
            }
            share.setOnClickListener {
                currentPost?.let { post ->
                    val shareIntent = Intent().apply {
                        action = Intent.ACTION_SEND
                        putExtra(Intent.EXTRA_TEXT, post.content)
                        type = "text/plain"
                    }
                    val chooserIntent = Intent.createChooser(
                        shareIntent,
                        getString(R.string.share_post_via)
                    )
                    startActivity(chooserIntent)
                    viewModel.shareById(post.id)
                }
            }
            avatar.setOnClickListener {
                currentPost?.let { post ->
                    Toast.makeText(requireContext(), "Profile: ${post.author}", Toast.LENGTH_SHORT).show()
                    viewModel.increaseViews(post.id)
                }
            }
            menu.setOnClickListener { view ->
                currentPost?.let { post -> showPopupMenu(view, post) }
            }
        }
    }
    private fun showPopupMenu(anchor: View, post: Post) {
        PopupMenu(requireContext(), anchor).apply {
            inflate(R.menu.post_menu)
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.edit -> {
                        val bundle = Bundle().apply {
                            putString("postContent", post.content)
                        }
                        findNavController().navigate(
                            R.id.action_postDetailFragment_to_newPostFragment,
                            bundle
                        )
                        true
                    }
                    R.id.remove -> {
                        viewModel.removeById(post.id)
                        Toast.makeText(requireContext(), R.string.post_removed, Toast.LENGTH_SHORT).show()
                        findNavController().popBackStack()
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
    companion object {
        const val POST_ID_ARG = "postId"
    }

}
