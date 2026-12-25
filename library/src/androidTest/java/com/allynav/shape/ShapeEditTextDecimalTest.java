package com.allynav.shape;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import android.content.Context;
import android.graphics.Rect;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.method.PasswordTransformationMethod;
import android.view.KeyEvent;
import android.view.inputmethod.EditorInfo;
import android.widget.LinearLayout;

import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.allynav.shape.view.ShapeEditText;

import org.junit.Test;
import org.junit.runner.RunWith;

/** 使用真实 Editable 和控件事件验证十进制舍入、回调时序及文本字段排除。 */
@RunWith(AndroidJUnit4.class)
public final class ShapeEditTextDecimalTest {

    /** 覆盖二进制浮点常见边界、进位和负数的 HALF_UP 行为。 */
    @Test
    public void decimalInputRoundsHalfUpWithoutBinaryConversion() {
        TestInput input = newInput();
        String[][] cases = {{"1.005", "1.01"}, {"1.004", "1.00"},
                {"9.999", "10.00"}, {"-1.005", "-1.01"}, {"-0.004", "0.00"}};
        for (String[] item : cases) {
            input.setText(item[0]);
            input.formatDecimalInput();
            assertEquals(item[1], input.getText().toString());
            input.getTextStateDelegate().refresh();
            assertEquals(item[1], input.getText().toString());
        }
    }

    /** 确认保存前更新同一个 Editable，使持有该对象的业务代码读取一致。 */
    @Test
    public void editableReplacementRoundsBeforeConfirmation() {
        TestInput input = newInput();
        input.setText("0");
        Editable editable = input.getText();
        editable.replace(0, editable.length(), "12.345");
        input.formatDecimalInput();
        assertEquals("12.35", editable.toString());
        assertEquals("12.35", input.getText().toString());
    }

    /** 经纬度可使用八位精度，正负坐标和补零均保留正确位数。 */
    @Test
    public void coordinatesUseEightPlaces() {
        TestInput input = newInput();
        input.setDecimalScale(8);
        input.setText("116.123456785");
        input.formatDecimalInput();
        assertEquals("116.12345679", input.getText().toString());
        input.setText("-31.123456784");
        input.formatDecimalInput();
        assertEquals("-31.12345678", input.getText().toString());
        input.setText("31.2");
        input.formatDecimalInput();
        assertEquals("31.20000000", input.getText().toString());
    }

    /** 逐位输入与一次粘贴得到相同结果，编辑中不提前舍入。 */
    @Test
    public void sequentialTypingRoundsOnlyOnce() {
        TestInput input = newInput();
        for (char digit : "1.2345".toCharArray()) {
            input.getText().append(digit);
        }
        assertEquals("1.2345", input.getText().toString());
        input.formatDecimalInput();
        assertEquals("1.23", input.getText().toString());
        input.setText("1.2345");
        input.formatDecimalInput();
        assertEquals("1.23", input.getText().toString());
    }

    /** 编辑期间保留中间态，未能解析的内容在格式化时保持原文。 */
    @Test
    public void incompleteInputRemainsEditable() {
        TestInput input = newInput();
        for (String text : new String[]{"", "-", ".", "-.", "1", "1."}) {
            input.setText(text);
            assertEquals(text, input.getText().toString());
        }
        for (String text : new String[]{"", "-", ".", "-."}) {
            input.setText(text);
            input.formatDecimalInput();
            assertEquals(text, input.getText().toString());
        }
    }

    /** 文本、账号、密码、电话和整数不因内容可解析为数字而被改写。 */
    @Test
    public void textPhoneIntegerAndPasswordRemainUnchanged() {
        TestInput input = newInput();
        int[] types = {InputType.TYPE_CLASS_TEXT,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD,
                InputType.TYPE_CLASS_PHONE, InputType.TYPE_CLASS_NUMBER,
                InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_VARIATION_PASSWORD
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL};
        for (int type : types) {
            input.setInputType(type);
            input.setText("001.23456");
            input.formatDecimalInput();
            assertEquals("001.23456", input.getText().toString());
        }
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setTransformationMethod(PasswordTransformationMethod.getInstance());
        input.setText("001.23456");
        input.formatDecimalInput();
        assertEquals("001.23456", input.getText().toString());
    }

    /** 需要保留前导零的数字标识可显式关闭舍入。 */
    @Test
    public void disabledPrecisionPreservesOriginalText() {
        TestInput input = newInput();
        input.setDecimalScale(-1);
        input.setText("001.23456");
        input.onEditorAction(EditorInfo.IME_ACTION_DONE);
        assertEquals("001.23456", input.getText().toString());
    }

    /** 业务失焦回调读取补足位数后的文本，且不依赖收键盘功能开关。 */
    @Test
    public void focusListenerReadsFormattedValue() {
        TestInput input = newInput();
        assertFalse(input.isCloseKeyboardEnabled());
        input.setText("1.2");
        String[] observed = {null};
        input.setOnFocusChangeListener((view, focused) -> {
            if (!focused) observed[0] = input.getText().toString();
        });
        input.dispatchFocusLoss();
        assertEquals("1.20", observed[0]);
    }

    /** 外部 IME 监听器即使消费事件，也能读取已格式化的文本。 */
    @Test
    public void editorListenerReadsFormattedValue() {
        TestInput input = newInput();
        input.setText("1.2");
        String[] observed = {null};
        input.setOnEditorActionListener((view, action, event) -> {
            observed[0] = view.getText().toString();
            return true;
        });
        input.onEditorAction(EditorInfo.IME_ACTION_DONE);
        assertEquals("1.20", observed[0]);
    }

    /** 数字键盘回车也会触发精度处理。 */
    @Test
    public void hardwareEnterFormatsValue() {
        TestInput input = newInput();
        input.setText("1.2");
        input.onKeyUp(KeyEvent.KEYCODE_NUMPAD_ENTER,
                new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_NUMPAD_ENTER));
        assertEquals("1.20", input.getText().toString());
    }

    /** 保留现有长度过滤器，选择范围依据过滤后的实际文本长度设置。 */
    @Test
    public void existingLengthFilterDoesNotCauseSelectionOverflow() {
        TestInput input = newInput();
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(3)});
        input.setText("1.2");
        input.setSelection(3);
        input.formatDecimalInput();
        assertEquals("1.2", input.getText().toString());
        assertEquals(3, input.getSelectionStart());
    }

    /** 状态刷新不得恢复被过滤器拒绝的字符。 */
    @Test
    public void stateRefreshKeepsFilteredProgrammaticText() {
        TestInput input = newInput();
        input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(4)});
        input.setText("12.345");
        assertEquals("12.3", input.getText().toString());
        input.setFilters(new InputFilter[0]);
        input.getTextStateDelegate().refresh();
        assertEquals("12.3", input.getText().toString());
    }

    /** 表单确认同时处理普通小数和经纬度，并保留同表单中的账号原文。 */
    @Test
    public void formConfirmationFormatsDecimalFieldsOnly() {
        TestInput normal = newInput();
        normal.setText("1.2345");
        TestInput coordinate = newInput();
        coordinate.setDecimalScale(8);
        coordinate.setText("116.123456785");
        TestInput account = newInput();
        account.setInputType(InputType.TYPE_CLASS_TEXT);
        account.setText("001.2345");
        LinearLayout form = new LinearLayout(normal.getContext());
        form.addView(normal);
        form.addView(coordinate);
        form.addView(account);
        ShapeEditText.formatDecimalInputs(form);
        assertEquals("1.23", normal.getText().toString());
        assertEquals("116.12345679", coordinate.getText().toString());
        assertEquals("001.2345", account.getText().toString());
    }

    /** 仅向测试暴露受保护的失焦回调，初始化和编辑行为仍由 ShapeEditText 提供。 */
    private static final class TestInput extends ShapeEditText {
        TestInput(Context context) {
            super(context);
        }

        void dispatchFocusLoss() {
            onFocusChanged(false, 0, (Rect) null);
        }
    }

    private TestInput newInput() {
        TestInput input = new TestInput(ApplicationProvider.getApplicationContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL
                | InputType.TYPE_NUMBER_FLAG_SIGNED);
        return input;
    }
}
