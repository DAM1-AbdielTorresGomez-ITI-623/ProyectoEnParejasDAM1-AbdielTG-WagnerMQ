package cr.ac.utn.rota.util

import android.graphics.drawable.Drawable
import android.net.Uri
import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.target.DrawableImageViewTarget
import cr.ac.utn.rota.R

object AvatarUtil {
    fun bind(image: ImageView, photoUrl: String?) {
        val manager = Glide.with(image)
        manager.clear(image)

        val background = image.background
        val left = image.paddingLeft
        val top = image.paddingTop
        val right = image.paddingRight
        val bottom = image.paddingBottom
        val uri = photoUrl?.let { Uri.parse(it) }
        val url = photoUrl?.takeIf { uri?.scheme == "https" && !uri.host.isNullOrBlank() }

        val request = manager.load(url)
            .placeholder(R.drawable.ic_rota_avatar_small)
            .fallback(R.drawable.ic_rota_avatar_small)
            .error(R.drawable.ic_rota_avatar_small)
            .diskCacheStrategy(DiskCacheStrategy.NONE)
            .circleCrop()
            .dontAnimate()

        val width = image.layoutParams.width
        val height = image.layoutParams.height
        if (width > 0 && height > 0) {
            request.override(width, height)
        }

        request.into(object : DrawableImageViewTarget(image) {
            override fun setResource(resource: Drawable?) {
                if (resource == null) {
                    image.background = background
                    image.setPadding(left, top, right, bottom)
                } else {
                    image.background = null
                    image.setPadding(0, 0, 0, 0)
                }
                super.setResource(resource)
            }
        })
    }
}
