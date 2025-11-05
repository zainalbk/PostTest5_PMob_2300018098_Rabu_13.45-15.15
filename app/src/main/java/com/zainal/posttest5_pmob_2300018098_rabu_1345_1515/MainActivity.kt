package com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.ui

import android.app.AlertDialog
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.R
import com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.data.DatabasePost
import com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.data.Post
import com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.databinding.ActivityMainBinding
import com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.databinding.DialogAddEditPostBinding
import com.zainal.posttest5_pmob_2300018098_rabu_1345_1515.util.AppExecutor

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: DatabasePost
    private lateinit var appExecutor: AppExecutor
    private lateinit var adapter: PostAdapter

    private var selectedImageUri: Uri? = null
    private var dialogBinding: DialogAddEditPostBinding? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            dialogBinding?.imgPreview?.apply {
                visibility = View.VISIBLE
                setImageURI(uri)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        db = DatabasePost.getDatabase(applicationContext)
        appExecutor = AppExecutor()

        setupRecyclerView()
        setupStorySection()
        insertDefaultData()
        observePosts()

        binding.fabAdd.setOnClickListener { showDialog(null) }
    }

    private fun setupRecyclerView() {
        adapter = PostAdapter(mutableListOf(), { post ->
            showDialog(post)
        }, { post ->
            appExecutor.diskIO.execute {
                db.postDao().delete(post)
                appExecutor.mainThread.execute {
                    Toast.makeText(this, "Post '${post.username}' dihapus", Toast.LENGTH_SHORT).show()
                }
            }
        })

        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }

    private fun setupStorySection() {
        val storyNames = listOf(
            "anakngopi.id", "santuyaja_", "makanterus88", "sobatonline", "ciamikbanget", "recehanhariini"
        )

        val container = binding.storyContainer
        container.removeAllViews()

        for (i in storyNames.indices) {
            val storyView = layoutInflater.inflate(R.layout.item_story, container, false)
            val imgProfile = storyView.findViewById<ImageView>(R.id.imgStory)
            val tvName = storyView.findViewById<TextView>(R.id.tvStoryName)

            val avatarResId = resources.getIdentifier("avatar_${(i % 7) + 1}", "drawable", packageName)
            if (avatarResId != 0) {
                imgProfile.setImageResource(avatarResId)
            } else {
                imgProfile.setImageResource(R.drawable.avatar_1) // fallback
            }

            tvName.text = storyNames[i]

            storyView.setOnClickListener {
                Toast.makeText(this, "Story dari ${storyNames[i]}", Toast.LENGTH_SHORT).show()
            }

            container.addView(storyView)
        }
    }
    private fun insertDefaultData() {
        appExecutor.mainThread.execute {
            val live = db.postDao().getAllPosts()
            if (live.value.isNullOrEmpty()) {
                appExecutor.diskIO.execute {
                    val dao = db.postDao()
                    val defaults = listOf(
                        Post(0, "anakngopi.id", "Ngopi Bang", "img1"),
                        Post(0, "makanterus88", "Sedap nyee", "img2"),
                        Post(0, "santuyaja_", "Biarlah liburan menjadi obat untuk pikiran yang lelah.", "img3"),
                    )
                    defaults.forEach { dao.insert(it) }
                }
            }
        }
    }

    private fun observePosts() {
        db.postDao().getAllPosts().observe(this, Observer { list ->
            adapter.updateData(list)
        })
    }

    private fun showDialog(post: Post?) {
        selectedImageUri = null

        dialogBinding = DialogAddEditPostBinding.inflate(LayoutInflater.from(this))
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding!!.root)
            .create()

        val isEdit = post != null
        dialogBinding!!.dialogTitle.text = if (isEdit) "Edit Post" else "Tambah Post Baru"
        dialogBinding!!.subTitle.text = if (isEdit) "Ubah data postingan" else "Buat posting baru"
        dialogBinding!!.etUsername.setText(post?.username ?: "")
        dialogBinding!!.etCaption.setText(post?.caption ?: "")

        if (isEdit && !post!!.imageUri.isNullOrEmpty()) {
            dialogBinding!!.imgPreview.visibility = View.VISIBLE
            if (post.imageUri.startsWith("content")) {
                dialogBinding!!.imgPreview.setImageURI(Uri.parse(post.imageUri))
            } else {
                val resId = resources.getIdentifier(post.imageUri, "drawable", packageName)
                if (resId != 0) dialogBinding!!.imgPreview.setImageResource(resId)
            }
        } else {
            dialogBinding!!.imgPreview.visibility = View.GONE
        }

        dialogBinding!!.btnAddImage.setOnClickListener {
            pickImage.launch("image/*")
        }

        dialogBinding!!.btnSave.setOnClickListener {
            val username = dialogBinding!!.etUsername.text.toString().trim()
            val caption = dialogBinding!!.etCaption.text.toString().trim()

            if (username.isEmpty() || caption.isEmpty()) {
                Toast.makeText(this, "Isi semua kolom dulu", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val uriString = selectedImageUri?.toString() ?: post?.imageUri ?: "img1"
            val newPost = Post(id = post?.id ?: 0, username = username, caption = caption, imageUri = uriString)

            appExecutor.diskIO.execute {
                val dao = db.postDao()
                if (isEdit) dao.update(newPost) else dao.insert(newPost)
                appExecutor.mainThread.execute {
                    Toast.makeText(this, if (isEdit) "Post diperbarui" else "Post ditambahkan", Toast.LENGTH_SHORT).show()
                    dialog.dismiss()
                }
            }
        }

        dialog.show()
    }
}
