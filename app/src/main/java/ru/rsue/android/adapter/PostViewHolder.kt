package ru.rsue.android.adapter
import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.widget.PopupMenu
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import ru.rsue.android.dto.Post
import ru.rsue.android.util.FormatUtils
import ru.rsue.android.databinding.CardPostBinding
import ru.rsue.android.R
import ru.rsue.android.databinding.ItemVideoBinding

class PostViewHolder(
    private val binding: CardPostBinding,
    private val listener: OnPostInteractionListener
) : RecyclerView.ViewHolder(binding.root) {
    fun bind(post: Post) {
        binding.apply {
            author.text = post.author
            published.text = post.published
            content.text = post.content
            like.isChecked = post.likedByMe
            like.text = FormatUtils.formatCount(post.likes)
            share.text = FormatUtils.formatCount(post.shares)
            views.text = FormatUtils.formatCount(post.views)
            if (post.video.isNullOrBlank()) {
                videoContainer.visibility = View.GONE
                videoContainer.removeAllViews()
            } else {
                videoContainer.visibility = View.VISIBLE
                videoContainer.removeAllViews()
                val videoBinding = ItemVideoBinding.inflate(
                    LayoutInflater.from(itemView.context), videoContainer, true
                )
                videoBinding.videoUrl.text = post.video
                videoContainer.setOnClickListener {
                    openVideo(post.video)
                }
            }
            like.setOnClickListener {
                listener.onLike(post)
            }
            share.setOnClickListener {
                listener.onShare(post)
            }
            avatar.setOnClickListener {
                listener.onAvatarClick(post)
            }
            menu.setOnClickListener { view ->
                showPopupMenu(view, post)
            }
            root.setOnClickListener {
                listener.onPostClick(post)
            }
        }
    }
    private fun openVideo(videoUrl: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))
        val packageManager = itemView.context.packageManager

        try {
            if (intent.resolveActivity(packageManager) != null) {
                itemView.context.startActivity(intent)
            } else {
                Toast.makeText(itemView.context, R.string.error_no_video_app, Toast.LENGTH_SHORT).show()
            }
        } catch (e: Exception) {
            Toast.makeText(itemView.context, R.string.error_cannot_open_video, Toast.LENGTH_SHORT).show()
        }
    }
    private fun showPopupMenu(anchor: View, post: Post) {
        PopupMenu(anchor.context, anchor).apply {
            inflate(R.menu.post_menu)
            setOnMenuItemClickListener { menuItem ->
                when (menuItem.itemId) {
                    R.id.edit -> {
                        listener.onEdit(post)
                        true
                    }
                    R.id.remove -> {
                        listener.onRemove(post)
                        true
                    }
                    else -> false
                }
            }
            show()
        }
    }
}

