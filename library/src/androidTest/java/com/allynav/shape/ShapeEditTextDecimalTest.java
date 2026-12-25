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

/** ʹ����ʵ Editable ��ؼ��¼���֤ʮ�������롢ҵ��ص�ʱ���ı��ֶ��ų��� */
@RunWith(AndroidJUnit4.class)
public final class ShapeEditTextDecimalTest {

    /** ���Ƕ����Ƹ��㳣�����㡢��λ�͸����� HALF_UP ���塣 */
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

    /** ȷ�ϰ�ť�����ύ��ͬһ�� Editable �Ϳؼ��ı���ʹ���������� */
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

    /** ��γ��ʹ�ð�λ���ȣ��������궼�ܱ�����ȷ��С��λ�� */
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

    /** ��λ�����ճ������ֵ����һ�£������������λʱ��ǰ��������ۼƽ�λ�� */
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

    /** �۽�����ʱ����δ����ı������ⲹ���谭�������롣 */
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

    /** �ı��е����֡��˺ź����붼������Ϊ�ɽ���Ϊ���־ͱ��Զ���д�� */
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

    /** ��Ҫ����ǰ�������ֵ��ʶ������ʽ�ر����롣 */
    @Test
    public void disabledPrecisionPreservesOriginalText() {
        TestInput input = newInput();
        input.setDecimalScale(-1);
        input.setText("001.23456");
        input.onEditorAction(EditorInfo.IME_ACTION_DONE);
        assertEquals("001.23456", input.getText().toString());
    }

    /** ʧ������ص�ִ��ǰ�Ѿ�������λ�����Ҳ������ռ��̹��ܿ��ء� */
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

    /** �ⲿ IME ��������ʹ�����¼���Ҳ��������Ѿ��淶�����ı��� */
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

    /** Ӳ�����ּ��̻س�Ҳ�ܲ��뾫�ȡ� */
    @Test
    public void hardwareEnterFormatsValue() {
        TestInput input = newInput();
        input.setText("1.2");
        input.onKeyUp(KeyEvent.KEYCODE_NUMPAD_ENTER,
                new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_NUMPAD_ENTER));
        assertEquals("1.20", input.getText().toString());
    }

    /** ԭ�г��ȹ������������̻����ı���ѡ��Χ������ʵ�ʳ���Ϊ׼�� */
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

    /** ���˺���ı�����״̬Ĭ��ֵ�����ȡ������Ҳ���ָܻ������ܾ����ַ��� */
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

    /** ����ȷ�������ύ��ͨ��ֵ�;�γ�ȣ�ͬʱ����ͬһ�����е��˺�ԭ�ġ� */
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

    /** ����ֻ��¶�ܱ����Ľ����¼�����������ʼ��ֱ��ʹ�� ShapeEditText�� */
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
