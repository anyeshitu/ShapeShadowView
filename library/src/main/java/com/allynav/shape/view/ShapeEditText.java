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
 *    author : Android ���Ӹ�
 *    github : https://github.com/getActivity/ShapeView
 *    time   : 2021/07/17
 *    desc   : ֧�� Shape ������״̬����ɫ���������ߵ� EditText
 *
 * <p>����� Editable �������ڼ����� AppCompatEditText ���𡣱���ֻͬ�����������ֻ��ơ�
 * ��ѡ״̬�ı���ʮ���ƾ��ȣ��Լ�һ��Ĭ�Ϲرյ��ռ���ί�С�</p>
 */
public class ShapeEditText extends AppCompatEditText implements
        IGetShapeDrawableBuilder, IGetTextColorBuilder, IGetTextStateDelegate {

    private static final ShapeEditTextStyleable STYLEABLE = new ShapeEditTextStyleable();

    private final ShapeDrawableBuilder mShapeDrawableBuilder;
    private final TextColorBuilder mTextColorBuilder;
    private final TextStateDelegate mTextStateDelegate;
    private final CloseKeyboardEditTextDelegate mCloseKeyboardEditTextDelegate;
    /** ��ͨС��������λ����γ����ʽ���ð�λ��-1 ��ʾ��������ԭ�ġ� */
    private int mDecimalScale = 2;
    /** ��ֹ�����ı�����ҵ����������ٴν��뾫�ȴ����� */
    private boolean mFormattingDecimal;

    public ShapeEditText(Context context) {
        this(context, null);
    }

    public ShapeEditText(Context context, AttributeSet attrs) {
        this(context, attrs, androidx.appcompat.R.attr.editTextStyle);
    }

    public ShapeEditText(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);

        // ���� Builder ������Ը��ƺ��������� TypedArray����Ӧ�ó�ʼ��ۡ�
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
            // ���Ȼ�Χ���������ܸı���Σ�״̬�ָ������¼ʵ����Ч���ı���
            mTextStateDelegate.onTextSet(getText());
        }
    }

    /**
     * ͬ���û�ֱ�ӱ༭�������ı��仯��
     *
     * <p>�������롢ɾ����ճ�����޸� EditText �� Editable����ͨ������ص�֪ͨ�ؼ���
     * �������ٴν��� {@link #setText(CharSequence, BufferType)}�������������ͬ����
     * TextStateDelegate ��ʧ��ˢ��ʱֻ���õ� XML ���ʼ���׶α���ľ��ı���</p>
     *
     * <p>ί���ڲ�״̬�ı��л�Ҳ�ᾭ���˻ص���TextStateDelegate ��ʶ��������״̬ˢ��
     * �������䲢���Ըôλص����Ӷ�ֻ�����û�/ҵ�����õ�Ĭ���ı���</p>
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
        // �ȸ��½��� Shader���ٽ��� EditText �������֡�ѡ�����͹�ꡣ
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
        // ҵ�� IME ����������ֱ�ӱ����������������������ٷַ��ص���
        formatDecimalInput();
        // ��ִ�и���Ĭ�ϴ������ⲿ������������ί�б�֤��ɶ���һ��������̡�
        super.onEditorAction(actionCode);
        mCloseKeyboardEditTextDelegate.onEditorAction(actionCode);
    }

    @Override
    public boolean onKeyUp(int keyCode, android.view.KeyEvent event) {
        if (!event.isCanceled() && event.hasNoModifiers()
                && (keyCode == KeyEvent.KEYCODE_ENTER || keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER)) {
            formatDecimalInput();
        }
        // �����ȴ����������ݣ�ί������������ȷ�ϵ� Enter ̧���¼���
        boolean handled = super.onKeyUp(keyCode, event);
        return mCloseKeyboardEditTextDelegate.onKeyUp(keyCode, event) || handled;
    }

    @Override
    protected void onFocusChanged(boolean focused, int direction,
            android.graphics.Rect previouslyFocusedRect) {
        // �����֪ͨҵ�񽹵����������ǰ���������ʧ�������õ�ͬһ������ֵ��
        // ���๹���ڼ�Ҳ���ַܷ������¼�����ʱ Builder �;���������δ��ʼ����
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
        // �ؼ��Ƴ�ʱȡ��ί���еȴ�ִ�е�ȫѡ���񣬱���ҳ�����ٺ��Իص��ɿؼ���
        mCloseKeyboardEditTextDelegate.onDetachedFromWindow();
        super.onDetachedFromWindow();
    }

    @Override
    public TextStateDelegate getTextStateDelegate() {
        return mTextStateDelegate;
    }

    /** �����������ǿί�У����� Java �ж�̬���ػ�����������̡� */
    public CloseKeyboardEditTextDelegate getCloseKeyboardEditTextDelegate() {
        return mCloseKeyboardEditTextDelegate;
    }

    /** ���ص�ǰ�Ƿ�������ռ��̡��۽�ȫѡ��ʧ�����ع�������� */
    public boolean isCloseKeyboardEnabled() {
        return mCloseKeyboardEditTextDelegate.isEnabled();
    }

    /** ��̬������ر��������ǿ������ */
    public void setCloseKeyboardEnabled(boolean enabled) {
        mCloseKeyboardEditTextDelegate.setEnabled(enabled);
    }

    /** ����ת�ƽ��㲢���������̡� */
    public void closeKeyboard() {
        formatDecimalInput();
        mCloseKeyboardEditTextDelegate.closeKeyboard();
    }

    /** ����С�����ȣ�-1 ��ʾ���Զ���ʽ���� */
    public int getDecimalScale() {
        return mDecimalScale;
    }

    /**
     * ȷ�ϱ���ǰͳһ��ʽ�����е� ShapeEditText�������Գ��н���������
     *
     * @param root �����򵯴��ĸ� View���ı��������ֶ������ظ��������ų�����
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
     * ����С�����ȣ���ͨ����ʹ�� 2����γ��ʹ�� 8�����ֱ�ʶ��ʹ�� -1 ����ԭ�ġ�
     *
     * @param scale �Ǹ�С��λ���������ڹرո�ʽ���� -1
     * @throws IllegalArgumentException С�� -1 ʱ�׳�
     */
    public void setDecimalScale(int scale) {
        if (scale < -1) {
            throw new IllegalArgumentException("decimalScale must be at least -1");
        }
        mDecimalScale = scale;
    }

    /**
     * ��ʮ���� HALF_UP ������ǰ���룬������ת�ƽ����ȷ�ϰ�ť�ڶ�ȡǰ���á�
     *
     * <p>������ numberDecimal�����ơ��˺ŵ��ı������롢�绰���������뱣��ԭ�ġ�
     * �����ڼ䱣��ԭʼ���ȣ������༭ʱһ�����벢����λ����������λ���뷴�����롣
     * ��ֵ�����š�С�����δ������ݽ���ҵ��У�顣���г��Ⱥͷ�Χ
     * InputFilter ������Ч��������ѡ��Χ��ʵ���ı��������ã�������˺�Խ�硣</p>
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
            // ֱ�Ӵ��ַ������죬������ת double ���� 1.005 ��ʮ�����ٽ�ֵʧ�档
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
            // ԭ���޸�ͬһ�� Editable�������ִ�е�ҵ�� TextWatcher Ҳ��ȡ������ֵ��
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
        // EditText �����������۽��ͱ༭������ֻ��Ͽؼ������ĵ���ص���ڡ�
        if (mShapeDrawableBuilder.shouldBlockTouch()) {
            return false;
        }
        return super.performClick();
    }
}
