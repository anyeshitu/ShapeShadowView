package com.allynav.shape.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.text.Editable;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.util.AttributeSet;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.AppCompatEditText;
import com.allynav.shape.R;
import com.allynav.shape.builder.ShapeDrawableBuilder;
import com.allynav.shape.builder.TextColorBuilder;
import com.allynav.shape.config.IGetShapeDrawableBuilder;
import com.allynav.shape.config.IGetTextColorBuilder;
import com.allynav.shape.config.IGetTextStateDelegate;
import com.allynav.shape.other.CloseKeyboardEditTextDelegate;
import com.allynav.shape.other.TextStateDelegate;
import com.allynav.shape.styleable.ShapeEditTextStyleable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 *    author : Android 轮子哥
 *    github : https://github.com/getActivity/ShapeView
 *    time   : 2021/07/17
 *    desc   : 支持 Shape 背景、状态文字颜色和描边的 EditText
 *
 * <p>保留 AppCompatEditText 的 Editable 和编辑行为，补充状态文字、十进制精度处理，
 * 以及默认关闭的收键盘功能。</p>
 */
public class ShapeEditText extends AppCompatEditText implements
        IGetShapeDrawableBuilder, IGetTextColorBuilder, IGetTextStateDelegate {

    private static final ShapeEditTextStyleable STYLEABLE = new ShapeEditTextStyleable();

    private final ShapeDrawableBuilder mShapeDrawableBuilder;
    private final TextColorBuilder mTextColorBuilder;
    private final TextStateDelegate mTextStateDelegate;
    private final CloseKeyboardEditTextDelegate mCloseKeyboardEditTextDelegate;
    /** 普通小数默认保留两位，经纬度可显式设置八位，-1 表示保留输入原文。 */
    private int mDecimalScale = 2;
    /** 防止格式化触发业务监听器时再次进入精度处理。 */
    private boolean mFormattingDecimal;

    public ShapeEditText(Context context) {
        this(context, null);
    }

    public ShapeEditText(Context context, AttributeSet attrs) {
        this(context, attrs, androidx.appcompat.R.attr.editTextStyle);
    }

    public ShapeEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        // Builder 在回收 TypedArray 前读取属性，再应用控件初始外观。
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.ShapeEditText);
        mShapeDrawableBuilder = new ShapeDrawableBuilder(this, attrs, typedArray, STYLEABLE);
        mTextColorBuilder = new TextColorBuilder(this, typedArray, STYLEABLE);
        mTextStateDelegate = new TextStateDelegate(this, attrs);
        mCloseKeyboardEditTextDelegate = new CloseKeyboardEditTextDelegate(
                this, typedArray.getBoolean(
                        R.styleable.ShapeEditText_shape_closeKeyboardEnable, false));
        setDecimalScale(typedArray.getInt(R.styleable.ShapeEditText_shape_decimalScale, 2));
        typedArray.recycle();

        mShapeDrawableBuilder.intoBackground();
        mTextColorBuilder.intoTextColor();
        mTextStateDelegate.refresh();
    }

    @Override
    public void setTextColor(int color) {
        super.setTextColor(color);
        if (mTextColorBuilder == null) {
            return;
        }
        mTextColorBuilder.setTextColor(color);
    }

    @Override
    public void setText(CharSequence text, BufferType type) {
        if (mTextColorBuilder != null && mTextColorBuilder.isTextStrokeColorEnable()) {
            super.setText(mTextColorBuilder.buildStrokeFontSpannable(text), BufferType.SPANNABLE);
        } else {
            super.setText(text, type);
        }
        if (mTextStateDelegate != null) {
            // 以过滤器处理后的实际文本更新状态恢复值。
            mTextStateDelegate.onTextSet(getText());
        }
    }

    /**
     * 同步用户输入、删除和粘贴后发生的 Editable 变化。
     *
     * <p>直接编辑 Editable 不一定经过 setText，需要同步更新状态文字的默认值，
     * 避免失焦刷新时恢复为旧文本。委托内部的状态切换会自行识别，防止覆盖默认值。</p>
     */
    @Override
    protected void onTextChanged(CharSequence text, int start, int lengthBefore, int lengthAfter) {
        super.onTextChanged(text, start, lengthBefore, lengthAfter);
        if (mTextStateDelegate != null) {
            mTextStateDelegate.onEditableTextChanged(text);
        }
    }

    @Override
    protected void drawableStateChanged() {
        super.drawableStateChanged();
        if (mTextStateDelegate != null) {
            mTextStateDelegate.refresh();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        // 更新渐变 Shader 后，由 EditText 绘制文字、选区和光标。
        mTextColorBuilder.onDraw(this, canvas, getPaint());
        super.onDraw(canvas);
    }

    @Override
    public ShapeDrawableBuilder getShapeDrawableBuilder() {
        return mShapeDrawableBuilder;
    }

    @Override
    public TextColorBuilder getTextColorBuilder() {
        return mTextColorBuilder;
    }

    @Override
    public void onEditorAction(int actionCode) {
        // 在业务 IME 回调读取或保存文本前统一舍入。
        formatDecimalInput();
        // 保留父类和业务监听器处理，再执行组件的收键盘逻辑。
        super.onEditorAction(actionCode);
        mCloseKeyboardEditTextDelegate.onEditorAction(actionCode);
    }

    @Override
    public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (!event.isCanceled() && event.hasNoModifiers()
                && (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
            formatDecimalInput();
        }
        // 父类处理原有按键行为，委托补充普通回车和数字键盘回车。
        boolean handled = super.onKeyUp(keyCode, event);
        return mCloseKeyboardEditTextDelegate.onKeyUp(keyCode, event) || handled;
    }

    @Override
    protected void onFocusChanged(boolean focused, int direction,
            android.graphics.Rect previouslyFocusedRect) {
        // 在通知业务失焦监听器前格式化，使回调读取舍入后的文本。
        // 父类构造期间也可能分发焦点事件，此时 Builder 和精度属性尚未初始化。
        if (!focused && mShapeDrawableBuilder != null) {
            formatDecimalInput();
        }
        super.onFocusChanged(focused, direction, previouslyFocusedRect);
        if (mCloseKeyboardEditTextDelegate != null) {
            mCloseKeyboardEditTextDelegate.onFocusChanged(
                    focused, direction, previouslyFocusedRect);
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        // 控件移除时取消待执行的全选任务，避免页面销毁后访问旧控件。
        mCloseKeyboardEditTextDelegate.onDetachedFromWindow();
        super.onDetachedFromWindow();
    }

    @Override
    public TextStateDelegate getTextStateDelegate() {
        return mTextStateDelegate;
    }

    /** 返回输入框增强委托，可用于动态控制收键盘等行为。 */
    public CloseKeyboardEditTextDelegate getCloseKeyboardEditTextDelegate() {
        return mCloseKeyboardEditTextDelegate;
    }

    /** 返回是否启用收键盘、聚焦全选和失焦隐藏光标功能。 */
    public boolean isCloseKeyboardEnabled() {
        return mCloseKeyboardEditTextDelegate.isEnabled();
    }

    /** 动态开启或关闭输入框增强功能。 */
    public void setCloseKeyboardEnabled(boolean enabled) {
        mCloseKeyboardEditTextDelegate.setEnabled(enabled);
    }

    /** 先格式化输入，再转移焦点并隐藏软键盘。 */
    public void closeKeyboard() {
        formatDecimalInput();
        mCloseKeyboardEditTextDelegate.closeKeyboard();
    }

    /** 返回小数精度，-1 表示关闭自动格式化。 */
    public int getDecimalScale() {
        return mDecimalScale;
    }

    /**
     * 在确认保存前统一格式化表单中的 ShapeEditText，包括仍持有焦点的输入框。
     *
     * @param root 表单或弹窗的根 View，文本、密码和整数字段由各控件自行排除
     */
    public static void formatDecimalInputs(View root) {
        if (root instanceof ShapeEditText) {
            ((ShapeEditText) root).formatDecimalInput();
        } else if (root instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) root;
            for (int index = 0; index < group.getChildCount(); index++) {
                formatDecimalInputs(group.getChildAt(index));
            }
        }
    }

    /**
     * 设置小数精度，普通数值使用 2，经纬度使用 8，数字标识可设为 -1 保留原文。
     *
     * @param scale 非负的小数位数，-1 表示关闭自动格式化
     * @throws IllegalArgumentException 小于 -1 时抛出
     */
    public void setDecimalScale(int scale) {
        if (scale < -1) {
            throw new IllegalArgumentException("decimalScale must be at least -1");
        }
        mDecimalScale = scale;
    }

    /**
     * 按十进制 HALF_UP 规则格式化当前输入，可在确认按钮读取文本前主动调用。
     *
     * <p>仅处理启用状态下的 numberDecimal 输入，名称、账号等文本、密码、电话和整数
     * 保持原文。编辑过程中保留额外小数，完成编辑时一次舍入并补足位数。
     * 无法解析的中间态保持原文，交给业务校验。现有长度和范围 InputFilter 继续生效，
     * 选择范围依据实际文本长度设置，避免过滤后发生越界。</p>
     */
    public void formatDecimalInput() {
        int inputType = getInputType();
        if (mFormattingDecimal || mDecimalScale < 0 || !isEnabled()
                || (inputType & InputType.TYPE_MASK_CLASS) != InputType.TYPE_CLASS_NUMBER
                || (inputType & InputType.TYPE_NUMBER_FLAG_DECIMAL) == 0
                || (inputType & InputType.TYPE_MASK_VARIATION) == InputType.TYPE_NUMBER_VARIATION_PASSWORD
                || getTransformationMethod() instanceof PasswordTransformationMethod) {
            return;
        }
        Editable editable = getText();
        if (editable == null) {
            return;
        }
        String text = editable.toString();
        final String formatted;
        try {
            // 直接从字符串构造十进制数，避免先转 double 影响 1.005 等临界值。
            BigDecimal value = new BigDecimal(text.trim());
            formatted = value.setScale(mDecimalScale, RoundingMode.HALF_UP).toPlainString();
        } catch (NumberFormatException exception) {
            return;
        }
        if (text.equals(formatted)) {
            return;
        }
        int selectionStart = getSelectionStart();
        int selectionEnd = getSelectionEnd();
        mFormattingDecimal = true;
        try {
            // 原地更新同一个 Editable，业务 TextWatcher 可读取舍入后的文本。
            editable.replace(0, editable.length(), formatted);
            int length = length();
            setSelection(selectionStart < 0 ? length : Math.min(selectionStart, length),
                    selectionEnd < 0 ? length : Math.min(selectionEnd, length));
        } finally {
            mFormattingDecimal = false;
        }
    }

    @Override
    public boolean performClick() {
        // 保留 EditText 的聚焦和编辑行为，仅遵守控件声明的点击拦截配置。
        if (mShapeDrawableBuilder.shouldBlockTouch()) {
            return false;
        }
        return super.performClick();
    }
}
