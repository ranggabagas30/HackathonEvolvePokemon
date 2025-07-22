package multi.platform.evolve.shared.app.pokemondetail

import android.content.ClipData
import android.content.ClipDescription
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.SystemClock
import android.view.DragEvent
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.AnimationUtils
import android.widget.ImageView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.request.target.Target
import com.google.android.material.internal.ViewUtils
import multi.platform.core.shared.external.extensions.loadImage
import multi.platform.evolve.shared.R
import multi.platform.evolve.shared.databinding.BerryItemBinding
import multi.platform.evolve.shared.domain.evolve.entity.Berry
import multi.platform.evolve.shared.external.utility.ScaledDragShadowBuilder
import multi.platform.core.shared.R as cR

class BerryAdapter(
    private val widthRatio: Double = 1.0,
    private val height: Int = 0,
) : RecyclerView.Adapter<BerryAdapter.ViewHolder>() {
    var items = mutableListOf<Berry>()
    var types = mutableListOf<String>()
    var imageCaches = mutableListOf<Drawable>()

    inner class ViewHolder(
        private val binding: BerryItemBinding,
    ) : RecyclerView.ViewHolder(binding.root) {
        private val COLLECTIONS = "collections.jpg"
        private fun isLoading(item: Berry) = item.id == 0

        @Suppress("kotlin:S1186")
        fun bind(position: Int) {
            val item = items[position]
            val context = binding.root.context
            if (isLoading(item)) {
                val anim = AnimationUtils.loadAnimation(context, cR.anim.left_right)
                binding.shine.isVisible = true
                binding.shine.startAnimation(anim)
                anim.setAnimationListener(object : Animation.AnimationListener {
                    override fun onAnimationStart(p0: Animation?) {
                    }

                    override fun onAnimationEnd(p0: Animation?) {
                        binding.shine.startAnimation(anim)
                    }

                    override fun onAnimationRepeat(p0: Animation?) {
                    }

                })
            } else {
                binding.shine.isVisible = false
                item.image?.let {
                    binding.ivBerryItem.apply {
                        tag = position.toString()
                        setBackgroundResource(if (item.naturalGiftType?.name in types) R.drawable.bg_black50_round8 else android.R.color.transparent)
                        setImageOnTouchListener(this)
                        setImageOnDragListener(this)
                        Glide.with(context)
                            .load(it)
                            .listener(object : RequestListener<Drawable> {
                                override fun onLoadFailed(
                                    e: GlideException?,
                                    model: Any?,
                                    target: Target<Drawable>?,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    Thread.sleep(500)
                                    return false
                                }

                                override fun onResourceReady(
                                    resource: Drawable?,
                                    model: Any?,
                                    target: Target<Drawable>?,
                                    dataSource: com.bumptech.glide.load.DataSource?,
                                    isFirstResource: Boolean
                                ): Boolean {
                                    resource?.let { imageCaches.add(it) }
                                    Thread.sleep(500)
                                    return false
                                }
                            })
                            .into(this)
                    }
                }
            }
        }

        @Suppress("ClickableViewAccessibility")
        private fun setImageOnTouchListener(imageView: ImageView) {
            imageView.setOnTouchListener { v, event ->
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        val dragClipData = ClipData(
                            imageView.tag as? CharSequence,
                            arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN),
                            ClipData.Item(imageView.tag as? CharSequence)
                        )
                        for (i in 0 until 3) {
                            val inputStream = v.context.assets.open(COLLECTIONS)
                            BitmapFactory.decodeStream(inputStream)
                        }
                        v.startDragAndDrop(
                            dragClipData,
                            ScaledDragShadowBuilder(imageView, 2.0f),
                            null,
                            0,
                        )
                        true
                    }
                    MotionEvent.ACTION_UP -> {
                        v.performClick()
                        false
                    }
                    else -> false
                }
            }
        }

        private fun setImageOnDragListener(imageView: ImageView) {
            imageView.setOnDragListener { v, event ->
                when (event.action) {
                    DragEvent.ACTION_DRAG_STARTED -> {
                        if (event.clipDescription.label == imageView.tag) {
                            (v as? ImageView)?.setColorFilter(Color.LTGRAY)
                            v.invalidate()
                            true
                        } else true
                    }
                    DragEvent.ACTION_DRAG_ENDED -> {
                        (v as? ImageView)?.clearColorFilter()
                        v.invalidate()
                        true
                    }
                    else -> false
                }
            }
        }
    }

    @Suppress("RestrictedApi")
    override fun onCreateViewHolder(
        viewGroup: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding =
            BerryItemBinding.inflate(
                LayoutInflater.from(viewGroup.context),
                viewGroup,
                false
            )
        if (widthRatio != 1.0) binding.root.layoutParams.width =
            (viewGroup.measuredWidth * widthRatio).toInt()
        if (height != 0) binding.root.layoutParams.height =
            ViewUtils.dpToPx(binding.root.context, height).toInt()
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(viewHolder: ViewHolder, position: Int) {
        viewHolder.bind(position)
    }

    override fun getItemCount() = items.size

    fun clear() {
        val size = items.size
        items = mutableListOf()
        notifyItemRangeRemoved(0, size)
    }

    fun addItem(process: () -> Unit) {
        if (items.size > 0) clear()
        val sizeBefore = items.size
        process.invoke()
        val sizeAfter = items.size
        notifyItemRangeInserted(sizeBefore, sizeAfter - 1)
    }
}