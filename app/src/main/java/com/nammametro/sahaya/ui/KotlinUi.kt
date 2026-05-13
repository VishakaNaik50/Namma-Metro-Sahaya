package com.nammametro.sahaya.ui

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.AutoCompleteTextView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.view.setPadding
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.switchmaterial.SwitchMaterial
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.nammametro.sahaya.R

fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

object KotlinUi {
    fun scrollScreen(context: Context, content: LinearLayout.() -> Unit): ScrollView {
        return ScrollView(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(255, 253, 247), Color.rgb(246, 240, 252), Color.rgb(238, 249, 242))
            )
            isFillViewport = true
            addView(vertical(context).apply {
                setPadding(context.dp(18), context.dp(18), context.dp(18), context.dp(28))
                content()
            }, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
    }

    fun vertical(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    fun horizontal(context: Context): LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    fun LinearLayout.header(title: String, showBack: Boolean = true): TextView {
        val row = horizontal(context).apply {
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(
                    ContextCompat.getColor(context, R.color.metro_purple),
                    Color.rgb(124, 58, 237),
                    ContextCompat.getColor(context, R.color.metro_green)
                )
            ).apply {
                cornerRadius = context.dp(8).toFloat()
            }
            elevation = context.dp(5).toFloat()
            setPadding(context.dp(12), context.dp(12), context.dp(14), context.dp(12))
        }
        if (showBack) {
            row.addView(MaterialButton(context).apply {
                id = R.id.backButton
                icon = ContextCompat.getDrawable(context, R.drawable.ic_arrow_back)
                iconTint = ContextCompat.getColorStateList(context, android.R.color.white)
                text = ""
                minWidth = 0
                backgroundTintList = ColorStateList.valueOf(Color.argb(35, 255, 255, 255))
                setPadding(0, 0, 0, 0)
                cornerRadius = context.dp(28)
            }, LinearLayout.LayoutParams(context.dp(50), context.dp(50)))
        }
        val titleView = TextView(context).apply {
            text = title
            textSize = 28f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(Color.WHITE)
            includeFontPadding = false
        }
        row.addView(titleView, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
            marginStart = context.dp(8)
        })
        addView(row)
        return titleView
    }

    fun LinearLayout.title(text: String, size: Float = 28f): TextView = TextView(context).apply {
        this.text = text
        textSize = size
        typeface = Typeface.DEFAULT_BOLD
        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dp(18)
        })
    }

    fun LinearLayout.bodyCard(text: String = "", size: Float = 20f): TextView = TextView(context).apply {
        this.text = text
        textSize = size
        setLineSpacing(context.dp(4).toFloat(), 1f)
        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        setBackgroundResource(R.drawable.bg_card)
        elevation = context.dp(3).toFloat()
        setPadding(context.dp(18), context.dp(18), context.dp(18), context.dp(18))
        addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dp(16)
        })
    }

    fun LinearLayout.featureCard(
        title: String,
        body: String,
        accentColor: Int = ContextCompat.getColor(context, R.color.metro_purple)
    ): LinearLayout {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                intArrayOf(Color.WHITE, Color.rgb(250, 247, 255))
            ).apply {
                cornerRadius = context.dp(8).toFloat()
                setStroke(context.dp(1), Color.rgb(226, 220, 235))
            }
            elevation = context.dp(3).toFloat()
            setPadding(context.dp(16), context.dp(14), context.dp(16), context.dp(14))
        }
        card.addView(TextView(context).apply {
            text = title
            textSize = 21f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(accentColor)
        })
        card.addView(TextView(context).apply {
            text = body
            textSize = 18f
            setLineSpacing(context.dp(3).toFloat(), 1f)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        })
        addView(card, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dp(12)
        })
        return card
    }

    fun LinearLayout.button(text: String, outlined: Boolean = false, onClick: (() -> Unit)? = null): MaterialButton {
        return MaterialButton(context).apply {
            this.text = text
            isAllCaps = false
            textSize = 19f
            maxLines = 2
            gravity = Gravity.CENTER
            cornerRadius = context.dp(26)
            elevation = context.dp(4).toFloat()
            minHeight = context.dp(62)
            backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, R.color.metro_purple))
            setTextColor(Color.WHITE)
            if (outlined) {
                strokeWidth = context.dp(1)
                strokeColor = ContextCompat.getColorStateList(context, R.color.text_secondary)
                backgroundTintList = ContextCompat.getColorStateList(context, R.color.surface_warm)
                setTextColor(ContextCompat.getColor(context, R.color.metro_purple))
                elevation = context.dp(1).toFloat()
            }
            setOnClickListener { onClick?.invoke() }
            addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(66)).apply {
                topMargin = context.dp(12)
            })
        }
    }

    fun LinearLayout.input(hint: String, endIcon: Int? = null, onIconClick: (() -> Unit)? = null): AutoCompleteTextView {
        val box = TextInputLayout(context).apply {
            this.hint = hint
            boxBackgroundMode = TextInputLayout.BOX_BACKGROUND_OUTLINE
            boxBackgroundColor = Color.WHITE
            setBoxCornerRadii(context.dp(8).toFloat(), context.dp(8).toFloat(), context.dp(8).toFloat(), context.dp(8).toFloat())
            setBoxStrokeColorStateList(
                ColorStateList(
                    arrayOf(intArrayOf(android.R.attr.state_focused), intArrayOf()),
                    intArrayOf(ContextCompat.getColor(context, R.color.metro_purple), Color.rgb(205, 196, 215))
                )
            )
            hintTextColor = ContextCompat.getColorStateList(context, R.color.metro_purple)
            endIconMode = if (endIcon == null) TextInputLayout.END_ICON_DROPDOWN_MENU else TextInputLayout.END_ICON_CUSTOM
            endIcon?.let {
                endIconDrawable = ContextCompat.getDrawable(context, it)
                setEndIconOnClickListener { onIconClick?.invoke() }
            }
        }
        val input = AutoCompleteTextView(context).apply {
            inputType = 0
            threshold = 0
            textSize = 20f
            maxLines = 1
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setHintTextColor(Color.rgb(100, 92, 110))
            setDropDownBackgroundDrawable(ColorDrawable(Color.WHITE))
            dropDownHeight = context.dp(330)
            dropDownVerticalOffset = context.dp(4)
            setPadding(context.dp(4), 0, context.dp(8), 0)
            gravity = Gravity.CENTER_VERTICAL
        }
        box.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(72)))
        addView(box, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dp(12)
        })
        return input
    }

    fun LinearLayout.multilineInput(hint: String): TextInputEditText {
        val box = TextInputLayout(context).apply { this.hint = hint }
        val input = TextInputEditText(context).apply {
            textSize = 20f
            gravity = Gravity.TOP
            minLines = 4
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        }
        box.addView(input, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(150)))
        addView(box, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dp(14)
        })
        return input
    }

    fun LinearLayout.image(@DrawableRes res: Int, heightDp: Int = 190): ImageView {
        return ImageView(context).apply {
            setImageResource(res)
            scaleType = ImageView.ScaleType.CENTER_CROP
            setBackgroundResource(R.drawable.bg_card)
            clipToOutline = true
            elevation = context.dp(3).toFloat()
            addView(this, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(heightDp)).apply {
                topMargin = context.dp(12)
            })
        }
    }

    fun LinearLayout.recycler(): RecyclerView {
        val view = RecyclerView(context).apply {
            overScrollMode = View.OVER_SCROLL_NEVER
        }
        addView(view, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = context.dp(12)
        })
        return view
    }

    fun switchRow(context: Context, text: String): SwitchMaterial = SwitchMaterial(context).apply {
        this.text = text
        textSize = 20f
        setTextColor(ContextCompat.getColor(context, R.color.text_primary))
        setPadding(context.dp(8))
    }

    fun toggleGroup(context: Context): MaterialButtonToggleGroup = MaterialButtonToggleGroup(context).apply {
        isSingleSelection = true
    }

    fun spacer(context: Context, heightDp: Int): View = FrameLayout(context).apply {
        layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, context.dp(heightDp))
    }
}

fun LinearLayout.header(title: String, showBack: Boolean = true): TextView = with(KotlinUi) {
    this@header.header(title, showBack)
}

fun LinearLayout.title(text: String, size: Float = 28f): TextView = with(KotlinUi) {
    this@title.title(text, size)
}

fun LinearLayout.bodyCard(text: String = "", size: Float = 20f): TextView = with(KotlinUi) {
    this@bodyCard.bodyCard(text, size)
}

fun LinearLayout.featureCard(title: String, body: String, accentColor: Int): LinearLayout = with(KotlinUi) {
    this@featureCard.featureCard(title, body, accentColor)
}

fun LinearLayout.button(text: String, outlined: Boolean = false, onClick: (() -> Unit)? = null): MaterialButton = with(KotlinUi) {
    this@button.button(text, outlined, onClick)
}

fun LinearLayout.input(hint: String, endIcon: Int? = null, onIconClick: (() -> Unit)? = null): AutoCompleteTextView = with(KotlinUi) {
    this@input.input(hint, endIcon, onIconClick)
}

fun LinearLayout.multilineInput(hint: String): TextInputEditText = with(KotlinUi) {
    this@multilineInput.multilineInput(hint)
}

fun LinearLayout.image(@DrawableRes res: Int, heightDp: Int = 190): ImageView = with(KotlinUi) {
    this@image.image(res, heightDp)
}

fun LinearLayout.recycler(): RecyclerView = with(KotlinUi) {
    this@recycler.recycler()
}
