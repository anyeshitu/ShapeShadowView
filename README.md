# ShapeShadowView

`ShapeShadowView` ��һ������ Android View �� Shape UI library��

���� [ShapeView](https://github.com/getActivity/ShapeView) �Ŀؼ���ϵ��`shape_*` XML
���Ժ� Builder API Ϊ������������ [ShadowLayout](https://github.com/lihangleo2/ShadowLayout)
����Ӱ�ռ������ bitmap cache ˼·�������Ѿ����� ShapeDrawable ʵ�֣�ͨ��ֻ��Ҫ����
`ShapeShadowView`������Ҫ��ͬʱ����ԭ�� ShapeView��ShapeDrawable �� ShadowLayout��

## Features

- Shape��`rectangle`��`oval`��`line`��`ring`
- Corner radius��ͳһԲ�ǡ��ĽǶ���Բ�ǡ�Start/End Բ�ǡ�����/�ײ����Բ��
- Background��solid color��state color��custom `Drawable`��`VectorDrawable`��Ripple
- Border����ͨ�߿�state border��dashed border��dashed line
- Gradient��linear��radial��sweep������Ƕȡ�XML ��ɫ����
- Shadow��ģ���뾶��offset��spread���Գƿռ䡢�������ء�bitmap cache scale
- Text��state color��gradient��stroke��state text��Adaptive text��AutoFit��Marquee
- Image��state `tint`��state `src`��ͼƬ������ɫ�� blur shadow
- Container��Shape Բ�ǲü��� View�����ı��� View �Ĳ��������ֺ��¼�
- Controls��`ShapeSwitchButton`��`ShapeScrollIndicator`
- Java API������ ShapeView �� `Builder` ���÷�ʽ���޸ĺ���ʽ���� `into...()` ��Ч

## Table of Contents

- [Requirements](#requirements)
- [Installation](#installation)
- [Local Module](#local-module)
- [Components](#components)
- [Quick Start](#quick-start)
- [Shape and Background](#shape-and-background)
- [Gradient](#gradient)
- [Shadow](#shadow)
- [Ripple and Click State](#ripple-and-click-state)
- [Text Components](#text-components)
- [Image Components](#image-components)
- [ShapeSwitchButton](#shapeswitchbutton)
- [ShapeScrollIndicator](#shapescrollindicator)
- [ViewGroup Child Clipping](#viewgroup-child-clipping)
- [Java Builder API](#java-builder-api)
- [State Priority](#state-priority)
- [Compatibility Notes](#compatibility-notes)
- [License](#license)

## Requirements

- Android `minSdk 21`
- `compileSdk 35` or higher is recommended
- AndroidX
- Java 8

Ӧ��ģ�����ʹ������ Java 8 ���ã�

```groovy
android {
    compileOptions {
        sourceCompatibility JavaVersion.VERSION_1_8
        targetCompatibility JavaVersion.VERSION_1_8
    }
}
```

## Installation

### JitPack

�ڸ����̵� `settings.gradle` �� `settings.gradle.kts` �м��� JitPack repository��

Kotlin DSL��

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://jitpack.io")
    }
}
```

Groovy DSL��

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

��Ӧ�� module �� `build.gradle` �� `build.gradle.kts` �����ӵ�ǰ�汾��

Kotlin DSL��

```kotlin
dependencies {
    implementation("com.github.anyeshitu:ShapeShadowView:1.1.14")
}
```

Groovy DSL��

```groovy
dependencies {
    implementation 'com.github.anyeshitu:ShapeShadowView:1.1.14'
}
```

### Dependency compatibility

���е� Shape �ؼ��̳� AndroidX AppCompat �ؼ������������������¹���������

- `androidx.appcompat:appcompat:1.6.1`
- `androidx.constraintlayout:constraintlayout:2.2.1`
- `androidx.recyclerview:recyclerview:1.4.0`

Gradle ͨ���ᰴ�������̵� dependency resolution ����ѡ�����հ汾�������Ŀ��Ҫ�̶�
AppCompat �汾�������ų��⴫�ݵ� AppCompat��������������ͳһ�ṩ��

```groovy
implementation('com.github.anyeshitu:ShapeShadowView:1.1.14') {
    // ����������ͳһ���� AppCompat �汾���������������ı�������Ϊ��
    exclude group: 'androidx.appcompat', module: 'appcompat'
}
```

������ֻ���� dependency version conflict�����������������Զ��޸� theme��ʹ��
`MaterialButton`��Material inflater �� AppCompat dialog ʱ��Activity��Fragment ��
Dialog Context Ӧʹ��ƥ��� AndroidX/Material theme��

### JitPack troubleshooting

������� `401 Unauthorized` �� `Failed to resolve`��

1. ȷ�� GitHub repository Ϊ public��
2. ȷ�� JitPack repository �Ѽ��� `settings.gradle(.kts)`��������ֻ���� module �ļ���
3. ȷ�������汾��Ӧ�����͵� Git tag������ `1.1.14`��
4. �� JitPack ҳ����� tag �� build log��JitPack ��Ҫ�ܹ����ʹ����ֿ�� tag��

## Local Module

�Ѳֿ��е� `library` Ŀ¼���Ƶ�Ӧ�ù����У����磺

```text
your-project/
������ app/
������ shape-shadow-view/
��   ������ build.gradle.kts
������ settings.gradle.kts
```

�ڸ����� `settings.gradle.kts` �м��룺

```kotlin
include(":shape-shadow-view")
```

��Ӧ�� module �м��룺

```kotlin
dependencies {
    implementation(project(":shape-shadow-view"))
}
```

������� `library` Ŀ¼��Ƕ�׽ṹ��Ҳ����ӳ�� module path��

```kotlin
include(":shape-shadow-view")
project(":shape-shadow-view").projectDir = file("shape-shadow-view/library")
```

Groovy DSL��

```groovy
include ':shape-shadow-view'

dependencies {
    implementation project(':shape-shadow-view')
}
```

���ؽ�������Ƴ�ԭ��� ShapeView �� ShapeDrawable ����������ͬ�� class��resource
�� attribute ��ͻ��

```groovy
// ɾ����������
implementation 'com.github.getActivity:ShapeView:11.0'
implementation 'com.github.getActivity:ShapeDrawable:5.0'
```

����Ҫ�������� ShadowLayout��

## Components

### View

| Component | Class |
| --- | --- |
| ShapeView | `com.allynav.shape.view.ShapeView` |
| ShapeTextView | `com.allynav.shape.view.ShapeTextView` |
| ShapeButton | `com.allynav.shape.view.ShapeButton` |
| ShapeImageView | `com.allynav.shape.view.ShapeImageView` |
| ShapeRadioButton | `com.allynav.shape.view.ShapeRadioButton` |
| ShapeCheckBox | `com.allynav.shape.view.ShapeCheckBox` |
| ShapeEditText | `com.allynav.shape.view.ShapeEditText` |
| ShapeSwitchButton | `com.allynav.shape.view.ShapeSwitchButton` |
| ShapeScrollIndicator | `com.allynav.shape.view.ShapeScrollIndicator` |

### ViewGroup

| Component | Class |
| --- | --- |
| ShapeLinearLayout | `com.allynav.shape.layout.ShapeLinearLayout` |
| ShapeFrameLayout | `com.allynav.shape.layout.ShapeFrameLayout` |
| ShapeRelativeLayout | `com.allynav.shape.layout.ShapeRelativeLayout` |
| ShapeConstraintLayout | `com.allynav.shape.layout.ShapeConstraintLayout` |
| ShapeRecyclerView | `com.allynav.shape.layout.ShapeRecyclerView` |
| ShapeRadioGroup | `com.allynav.shape.layout.ShapeRadioGroup` |

Shape �ؼ�ͳһ�ṩ `getShapeDrawableBuilder()`���ı��ؼ������ṩ text Builder ��
`TextStateDelegate`��`ShapeImageView` �����ṩ image tint/source/blur shadow Builder��
`ShapeSwitchButton` �� `ShapeScrollIndicator` �Ƕ��������������ġ�

## Quick Start

���ڲ��ָ��ڵ����� `app` namespace��

```xml
xmlns:app="http://schemas.android.com/apk/res-auto"
```

����İ�ťͬʱʹ��Բ�ǡ�״̬ɫ��Ripple��dashed border ����ʵ shadow��

```xml
<com.allynav.shape.view.ShapeButton
    android:id="@+id/btn_main_test"
    android:layout_width="180dp"
    android:layout_height="56dp"
    android:gravity="center"
    android:text="ȷ��"
    android:textSize="16sp"
    app:shape_solidColor="#FFFFFFFF"
    app:shape_solidPressedColor="#FFF2F5F8"
    app:shape_radiusInTop="18dp"
    app:shape_radiusInBottom="10dp"
    app:shape_strokeColor="#FF5A8DDF"
    app:shape_strokeSize="1dp"
    app:shape_strokeDashSize="6dp"
    app:shape_strokeDashGap="4dp"
    app:shape_rippleEnable="true"
    app:shape_rippleColor="#1F000000"
    app:shape_shadowColor="#52000000"
    app:shape_shadowSize="14dp"
    app:shape_shadowOffsetY="5dp"
    app:shape_shadowSpread="1dp"
    app:shape_textColor="#FF202124"
    app:shape_textPressedColor="#FF000000" />
```

��Ӧ�� Java ��̬�޸ķ�ʽ��

```java
ShapeButton shapeButton = findViewById(R.id.btn_main_test);
shapeButton.setOnClickListener(new View.OnClickListener() {
    @Override
    public void onClick(View v) {
        shapeButton.getShapeDrawableBuilder()
                .setSolidColor(0xFF000000)
                .setStrokeColor(0xFF5A8DDF)
                // ShapeView ��� Builder ������� intoBackground() �Ż�Ӧ�á�
                .intoBackground();

        shapeButton.getTextColorBuilder()
                .setTextColor(0xFFFFFFFF)
                // TextColorBuilder ������� intoTextColor() �Ż�Ӧ�á�
                .intoTextColor();

        shapeButton.setText("��ɫ�Ѿ��ı���");
    }
});
```

## Shape and Background

### Common shape attributes

���ر�˵���⣬�������������� Shape View �� Shape ViewGroup��`dimension` �� XML ��
����ʹ�� `dp`��Java Builder �ĳߴ����ʹ�� `px`��

| Attribute | Format / values | Default | Description |
| --- | --- | --- | --- |
| `shape_type` | `rectangle`, `oval`, `line`, `ring` | `rectangle` | Shape ���� |
| `shape_width` | dimension | unset | Drawable �ڲ����ȣ�����ͬ�� `layout_width` |
| `shape_height` | dimension | unset | Drawable �ڲ��߶ȣ�����ͬ�� `layout_height` |
| `shape_solidColor` | color | transparent | Ĭ�� fill color |
| `shape_solidPressedColor` | color | fallback | pressed ״̬ fill color |
| `shape_solidCheckedColor` | color | fallback | checked ״̬ fill color�������ھ��� checked state �Ŀؼ� |
| `shape_solidDisabledColor` | color | fallback | disabled ״̬ fill color |
| `shape_solidFocusedColor` | color | fallback | focused ״̬ fill color |
| `shape_solidSelectedColor` | color | fallback | selected ״̬ fill color |
| `shape_strokeColor` | color | transparent | Ĭ�� border color |
| `shape_strokePressedColor` | color | fallback | pressed ״̬ border color |
| `shape_strokeCheckedColor` | color | fallback | checked ״̬ border color�������ھ��� checked state �Ŀؼ� |
| `shape_strokeDisabledColor` | color | fallback | disabled ״̬ border color |
| `shape_strokeFocusedColor` | color | fallback | focused ״̬ border color |
| `shape_strokeSelectedColor` | color | fallback | selected ״̬ border color |
| `shape_strokeSize` | dimension | `0dp` | border width |
| `shape_strokeDashSize` | dimension | `0dp` | dashed segment length������ 0 ʱ�������� |
| `shape_strokeDashGap` | dimension | `0dp` | dashed segment gap |

״̬�����Ƿ���Чȡ���ڿؼ��Ƿ��ܹ�������Ӧ�� Android `DrawableState`��������ͨ
`ShapeTextView` û�� `checked` state��`ShapeCheckBox`��`ShapeRadioButton` ��
`ShapeSwitchButton` �Ż�ʹ�� checked fill/border��û�в���ĳ��״̬ʱ���ؼ�����˵�
Ĭ��ֵ��

### Corner radius

```xml
<com.allynav.shape.view.ShapeView
    android:layout_width="200dp"
    android:layout_height="80dp"
    app:shape_radius="12dp"
    app:shape_radiusInTop="24dp"
    app:shape_radiusInBottom="6dp" />
```

| Attribute | Description |
| --- | --- |
| `shape_radius` | �ĸ���ͳһԲ�� |
| `shape_radiusInTop` | ͬʱ�������Ϻ�����Բ�ǣ�������չ���� |
| `shape_radiusInBottom` | ͬʱ�������º�����Բ�ǣ�������չ���� |
| `shape_radiusInTopLeft` | ������������Բ�� |
| `shape_radiusInTopStart` | ���� Start Բ�ǣ��Զ����� RTL |
| `shape_radiusInTopRight` | ������������Բ�� |
| `shape_radiusInTopEnd` | ���� End Բ�ǣ��Զ����� RTL |
| `shape_radiusInBottomLeft` | ������������Բ�� |
| `shape_radiusInBottomStart` | �ײ� Start Բ�ǣ��Զ����� RTL |
| `shape_radiusInBottomRight` | ������������Բ�� |
| `shape_radiusInBottomEnd` | �ײ� End Բ�ǣ��Զ����� RTL |

���ȼ��Ӹߵ���Ϊ���������򵥽� `Left/Right` > ��Է��򵥽� `Start/End` > ���Բ��
`Top/Bottom` > `shape_radius`������ͬʱ���� `shape_radiusInTop="20dp"` ��
`shape_radiusInTopLeft="4dp"` ʱ�����Ͻ�ʹ�� `4dp`�����Ͻ�ʹ�� `20dp`��

### State colors and custom Drawable

Shape ����ݵ�ǰ Android `DrawableState` ѡ�� fill �� border���� color �⣬Ҳ����Ϊ��
״ָ̬���Զ��屳����

| Attribute | Description |
| --- | --- |
| `shape_background` | Ĭ�ϱ�����֧�� color��bitmap��Vector �� XML `Drawable` |
| `shape_pressedBackground` | pressed ״̬���� |
| `shape_checkedBackground` | checked ״̬���� |
| `shape_disabledBackground` | disabled ״̬���� |
| `shape_focusedBackground` | focused ״̬���� |
| `shape_selectedBackground` | selected ״̬���� |

```xml
<com.allynav.shape.view.ShapeButton
    android:layout_width="160dp"
    android:layout_height="48dp"
    android:text="�ύ"
    app:shape_radius="12dp"
    app:shape_background="@drawable/button_normal"
    app:shape_pressedBackground="@drawable/button_pressed"
    app:shape_disabledBackground="#FFDADCE0" />
```

ָ��״̬�� custom `Drawable` ������ͬһ״̬�� fill/border color��û�����õ�״̬����
���˵�Ĭ�ϱ�����Ĭ�� Shape��

### Line and ring

`shape_type="line"` ʱʹ�� `shape_lineGravity` ��������λ�á���ѡ flag ����
`top`��`bottom`��`left`��`right`��`start`��`end`��`center`��Ҳ�������ʹ�á�

```xml
<com.allynav.shape.view.ShapeView
    android:layout_width="match_parent"
    android:layout_height="1dp"
    app:shape_type="line"
    app:shape_lineGravity="center"
    app:shape_strokeColor="#FF607D8B"
    app:shape_strokeSize="1dp"
    app:shape_strokeDashSize="6dp"
    app:shape_strokeDashGap="4dp" />
```

`shape_type="ring"` ʱ����ʹ�����²�����

| Attribute | Description |
| --- | --- |
| `shape_ringInnerRadiusSize` | inner radius�������� ratio |
| `shape_ringInnerRadiusRatio` | Shape �ߴ���Ը� ratio �õ� inner radius |
| `shape_ringThicknessSize` | ring thickness�������� ratio |
| `shape_ringThicknessRatio` | Shape �ߴ���Ը� ratio �õ� thickness |

## Gradient

### XML attributes

Fill �� border ��֧�� linear��radial��sweep ���� gradient�����Խ���֧��Ԥ�跽���
����Ƕȣ�radial/sweep ʹ�� center �� radius ������

| Attribute | Description |
| --- | --- |
| `shape_solidGradientStartColor` | fill gradient start color |
| `shape_solidGradientCenterColor` | ��ѡ fill gradient center color |
| `shape_solidGradientEndColor` | fill gradient end color |
| `shape_solidGradientColors` | `@array` ��ɫ fill gradient�������� start/center/end |
| `shape_solidGradientType` | `linear`��`radial`��`sweep` |
| `shape_solidGradientOrientation` | ���� gradient ���� |
| `shape_solidGradientAngle` | ����Ƕ����� gradient�������� orientation |
| `shape_solidGradientCenterX` | radial/sweep center X��Ĭ�� `0.5` |
| `shape_solidGradientCenterY` | radial/sweep center Y��Ĭ�� `0.5` |
| `shape_solidGradientRadius` | radial radius |
| `shape_strokeGradientStartColor` | border gradient start color |
| `shape_strokeGradientCenterColor` | ��ѡ border gradient center color |
| `shape_strokeGradientEndColor` | border gradient end color |
| `shape_strokeGradientColors` | `@array` ��ɫ border gradient |
| `shape_strokeGradientOrientation` | border gradient ���� |
| `shape_strokeGradientAngle` | ����Ƕ� border gradient |

���� gradient �� orientation��

| Value | Direction |
| --- | --- |
| `leftToRight` / `startToEnd` | ���� / Start �� End |
| `rightToLeft` / `endToStart` | �ҵ��� / End �� Start |
| `bottomToTop` | �µ��� |
| `topToBottom` | �ϵ��� |
| `topLeftToBottomRight` / `topStartToBottomEnd` | ���ϵ����� |
| `bottomLeftToTopRight` / `bottomStartToTopEnd` | ���µ����� |
| `topRightToBottomLeft` / `topEndToBottomStart` | ���ϵ����� |
| `bottomRightToTopLeft` / `bottomEndToTopStart` | ���µ����� |

angle ʹ�� Android gradient ������ϰ�ߣ�`0` ��Ϊ���ң�`90` ��Ϊ�µ��ϣ�֧������
������������ angle �󣬸ò�� orientation ������Ч��

### XML multi-color gradient

����������Ҫ���� color��δָ�� positions ʱ����ɫ���Ⱦ�λ�÷ֲ���

```xml
<!-- res/values/colors.xml �� res/values/arrays.xml -->
<array name="shape_card_gradient">
    <item>#FF3B82F6</item>
    <item>#FF22C55E</item>
    <item>#FFF59E0B</item>
    <item>#FFEF4444</item>
</array>
```

```xml
<com.allynav.shape.view.ShapeTextView
    android:layout_width="200dp"
    android:layout_height="52dp"
    android:gravity="center"
    android:text="��ɫ����"
    app:shape_radius="8dp"
    app:shape_solidGradientColors="@array/shape_card_gradient"
    app:shape_solidGradientAngle="35"
    app:shape_strokeGradientColors="@array/shape_card_gradient"
    app:shape_strokeGradientAngle="125"
    app:shape_strokeSize="2dp" />
```

## Shadow

��Ӱʹ�� bitmap cache �� blur mask ���ƣ�������ϵͳ `elevation`����� shadow �� color��
blur size��offset��spread ��ռλ�ռ䶼���Զ������ơ�

| Attribute | Format | Default | Description |
| --- | --- | --- | --- |
| `shape_shadowSize` | dimension | `0dp` | blur radius������ 0 ������ |
| `shape_shadowColor` | color | `#40000000` | shadow color and alpha |
| `shape_shadowOffsetX` | dimension | `0dp` | ˮƽƫ�ƣ���ֵ���� |
| `shape_shadowOffsetY` | dimension | `0dp` | ��ֱƫ�ƣ���ֵ���� |
| `shape_shadowSpread` | dimension | `0dp` | blur ǰ�������ŵľ��� |
| `shape_shadowSymmetry` | boolean | `false` | ���ҡ����·ֱ�ʹ�öԳ� inset |
| `shape_shadowHidden` | boolean | `false` | ��ʱ�������� shadow |
| `shape_shadowHiddenLeft` | boolean | `false` | ������� shadow ��ȡ���ò�ռλ |
| `shape_shadowHiddenTop` | boolean | `false` | ���ض��� shadow ��ȡ���ò�ռλ |
| `shape_shadowHiddenRight` | boolean | `false` | �����Ҳ� shadow ��ȡ���ò�ռλ |
| `shape_shadowHiddenBottom` | boolean | `false` | ���صײ� shadow ��ȡ���ò�ռλ |
| `shape_shadowBitmapScale` | float | `0.5` | shadow cache scale������ʱ����Ϊ `0.25..1.0` |

```xml
<com.allynav.shape.view.ShapeTextView
    android:layout_width="220dp"
    android:layout_height="96dp"
    android:gravity="center"
    android:text="��ʵ��Ӱ"
    app:shape_solidColor="#FFFFFFFF"
    app:shape_radius="14dp"
    app:shape_shadowColor="#66000000"
    app:shape_shadowSize="16dp"
    app:shape_shadowOffsetY="6dp"
    app:shape_shadowSpread="1dp"
    app:shape_shadowSymmetry="false"
    app:shape_shadowBitmapScale="0.5" />
```

��Ӱ�ռ�λ�� View �����߽��ڣ��̶����߻�ͬʱ���� Shape �� shadow inset���ߴ��Сʱ��
�������ݿ��ܱ�ѹ������ҪΪ shadow Ԥ���㹻�Ŀ��ߡ�`ShapeLayout` �Ŀ�������������Ҳ
���� shadow inset ��Ӧ���١�

## Ripple and Click State

### Ripple

`shape_rippleEnable` Ĭ�Ϲرգ�������ʹ�� Android `RippleDrawable`�������ݵ�ǰ Shape
�������� mask��Բ��λ�ò�����־��� ripple��

```xml
app:shape_rippleEnable="true"
app:shape_rippleColor="#26007AFF"
```

| Attribute | Format | Default | Description |
| --- | --- | --- | --- |
| `shape_rippleEnable` | boolean | `false` | �Ƿ����� Android native Ripple |
| `shape_rippleColor` | color | `#24000000` | Ripple color |

### Non-clickable but enabled

`shape_clickable` �ǿ�����Ľ������أ��� `android:enabled` ���룺

- `shape_clickable="false"` ʱ���ؼ��Ա��� `enabled=true`������ enabled ״̬������ɫ��
  ͼƬ tint/src ������ state �߼���Ȼ��Ч��
- �ؼ���������Ӧ click������ Shape ViewGroup���� View �Կɼ��������Լ��Ĵ����¼���
- `shape_nonClickableBackground` ��ָ����״̬ʹ�õ� color �� custom `Drawable`��
- `android:enabled="false"` ��Ȼ���Ƚ��� disabled state�����ᱻ����Ϊֻ�ǲ��ɵ����

```xml
<com.allynav.shape.view.ShapeButton
    android:layout_width="160dp"
    android:layout_height="48dp"
    android:enabled="true"
    android:text="�ݲ��ɵ��"
    app:shape_clickable="false"
    app:shape_nonClickableBackground="#FFBDBDBD"
    app:shape_solidColor="#FF1976D2" />
```

## Text Components

��ͨ text color��gradient �� stroke ������ `ShapeTextView`��`ShapeButton`��
`ShapeEditText`��`ShapeCheckBox` �� `ShapeRadioButton`��`checked` text color ֻ���ڿؼ�
���� checked state ʱ�Ż���Ч��

### Text color, gradient and stroke

| Attribute | Description |
| --- | --- |
| `shape_textColor` | Ĭ�� text color��δ����ʱʹ�� `android:textColor` |
| `shape_textPressedColor` | pressed text color |
| `shape_textCheckedColor` | checked text color�������� `CheckBox`��`RadioButton` �� checked �ؼ� |
| `shape_textDisabledColor` | disabled text color |
| `shape_textFocusedColor` | focused text color |
| `shape_textSelectedColor` | selected text color |
| `shape_textStartColor` | text gradient start color |
| `shape_textCenterColor` | ��ѡ text gradient center color |
| `shape_textEndColor` | text gradient end color |
| `shape_textGradientOrientation` | `horizontal` �� `vertical` |
| `shape_textStrokeColor` | text stroke color |
| `shape_textStrokeSize` | text stroke width |

ͬʱ���� text gradient start �� end color ������ text gradient��Java ��ͨ��
`getTextColorBuilder()` ���ã������� `intoTextColor()`��

### Stateful text content

�ı��ؼ�ͨ�� `TextStateDelegate` ֧�� state text��

| Attribute | Description |
| --- | --- |
| `shape_textPressed` | pressed ʱ��ʾ���ı� |
| `shape_textChecked` | checked ʱ��ʾ���ı� |
| `shape_textDisabled` | disabled ʱ��ʾ���ı� |
| `shape_textFocused` | focused ʱ��ʾ���ı� |
| `shape_textSelected` | selected ʱ��ʾ���ı� |

```xml
<com.allynav.shape.view.ShapeTextView
    android:layout_width="160dp"
    android:layout_height="48dp"
    android:text="�ύ"
    app:shape_textPressed="�ɿ��ύ"
    app:shape_textDisabled="�ݲ�����" />
```

`ShapeEditText` ��ͬ���û�ͨ���������롢ɾ����ճ�������� `Editable` ���ݣ�״̬�ı�
�ڲ��� `setText()` ���ᷴ������ȾĬ���ı�����������ʧ���󲻻�ָ��� XML ��ʼ����ֵ��

### Adaptive text and AutoFit

`ShapeTextView` �ṩ���׿ɶ�����������������������Ĭ�϶��رգ�

#### Fixed-height Adaptive text

���ڹ̶��߶ȿؼ����ڸ߶Ȳ���ʱѹ�� line spacing��������������ָ����ϲ��Դ�����

| Attribute | Default | Description |
| --- | --- | --- |
| `shape_adaptiveTextEnable` | `false` | �Ƿ��� fixed-height Adaptive text |
| `shape_adaptiveTextMode` | `reduceLines` | `reduceLines`��`reduceLineSpacing`��`reduceLineSpacingThenLines` |
| `shape_adaptiveMinLines` | `1` | ������������С���� |
| `shape_adaptiveMinLineSpacingExtra` | auto | `setLineSpacing` �� add �������� |

#### AutoFit text size

�����ڿ��ÿ������Զ���С�ֺţ�

| Attribute | Default | Description |
| --- | --- | --- |
| `shape_autoFitTextEnable` | `false` | �Ƿ��� AutoFit |
| `shape_autoFitMinTextSize` | `8sp` | ��С�ֺ� |
| `shape_autoFitMaxTextSize` | `android:textSize` | ����ֺ� |
| `shape_autoFitPrecision` | `0.5` | ���ֲ��Ҿ��� |
| `shape_textBaselineEnabled` | auto | �Ƿ��� `LinearLayout` �ṩ baseline |

AutoFit ����ʱ����û����ʽ���� `shape_textBaselineEnabled`���ؼ�Ĭ�ϲ���
`LinearLayout` ��� baseline������ GONE -> VISIBLE ���ֺű仯ʱ����������������Ҫ����
���߶���ʱ������ʽ���ã�

```xml
app:shape_textBaselineEnabled="true"
```

### Marquee

���� `shape_marqueeEnable` �󣬿ؼ����Զ�����Ϊ single line���������ղ��������ֺ���Ļ
�ɼ������� system Marquee��

| Attribute | Default | Description |
| --- | --- | --- |
| `shape_marqueeEnable` | `false` | �Ƿ��� system Marquee |
| `shape_marqueeRepeatLimit` | `-1` | �ظ�������`-1` ��ʾ����ѭ�� |
| `shape_marqueeRequireFullyVisible` | `false` | �Ƿ�Ҫ��ؼ�����λ����Ļ�ڲŹ��� |

```xml
<com.allynav.shape.view.ShapeTextView
    android:layout_width="180dp"
    android:layout_height="48dp"
    android:gravity="center_vertical"
    android:ellipsize="marquee"
    android:singleLine="true"
    android:text="�����ؼ����Ⱥ��Զ�������ʾ�ĳ��ı�"
    app:shape_marqueeEnable="true"
    app:shape_marqueeRepeatLimit="-1" />
```

������Ϊ�Ѿ��ɿؼ��ڲ�������

- �ı��Ӷ������л�Ϊ������ʱ���Զ��ؽ� layout �����´��� Marquee��
- �ؼ��� `GONE`/`INVISIBLE` ��Ϊ�ɼ��򸸲��������Ű�󣬻��ڳߴ��ȶ�ʱ�����жϡ�
- Ĭ��ֻҪ��ؼ��봰�ڴ��ڿɼ���������Ҫ�����ɼ�ʱ����
  `shape_marqueeRequireFullyVisible="true"`��
- Marquee �ڲ�Ϊ����������ʹ�õ� `selected=true` ��ҵ�� selected ״̬���롣

��ˣ�Marquee ���ᴥ�� `shape_textSelectedColor`��`shape_solidSelectedColor`��
`shape_selectedTint` �� selected state text��ҵ�������� `setSelected(true)` ʱ��
selected ״̬��Ȼ������Ч��

��Ҫҵ��ѡ��״̬�븸����ͬ��ʱ������ʹ�ã�

```xml
android:duplicateParentState="true"
```

### ShapeEditText

`numberDecimal` ����Ĭ��ʹ��ʮ���� `HALF_UP` �������룬������λС�����������롢
ճ���� `setText` �ڼ䱣��ԭʼ���ȣ�ʧ����IME ��ɡ�Ӳ���س��������ռ���ʱͳһ
���벢����С��λ���༭�еĿ�ֵ�����š�С����ᱣ�������ơ��˺ŵ��ı��Լ����롢�绰��
������������ԭ�ġ�

��γ��������ʽ���ð�λ���ȡ����������ռ��̿��ض�����Ч��

```xml
<com.allynav.shape.view.ShapeEditText
    android:layout_width="match_parent"
    android:layout_height="48dp"
    android:inputType="numberDecimal|numberSigned"
    app:shape_decimalScale="8" />
```

���ֱ�ʶ����Ҫ����ԭʼС���ַ���ʱ������ `shape_decimalScale="-1"`��Java �ɵ���
`setDecimalScale(2)`��`setDecimalScale(8)` �� `setDecimalScale(-1)`��ȷ�ϰ�ťδ����
ʧ��ʱ��Ӧ�ڶ�ȡǰ���� `formatDecimalInput()`�����г��Ⱥͷ�Χ������
������Ч�����÷�Ӧ�������辫�ȼ��������ַ����ȡ�
����������������ʱ����У��ͱ���ǰͳһ����
`ShapeEditText.formatDecimalInputs(formRoot)`������ͬʱ�������ڱ༭����ֵ�ֶΡ�

�ռ�����ǿĬ�Ϲرգ�ͨ���������Կ�����

```xml
<com.allynav.shape.view.ShapeEditText
    android:layout_width="match_parent"
    android:layout_height="48dp"
    android:inputType="numberDecimal"
    android:text="2.0"
    app:shape_closeKeyboardEnable="true" />
```

`shape_closeKeyboardEnable="true"` �ṩ��

- IME Done/Go/Enter action ���� keyboard
- hardware Enter ���� keyboard
- ��� focus ʱȫѡ�ı�
- ʧȥ focus ʱ���� cursor ����� selection
- �û��༭����ͬ��Ϊ `TextStateDelegate` �� default text

��̬���أ�

```java
shapeEditText.setCloseKeyboardEnabled(true);
shapeEditText.closeKeyboard();
```

### CheckBox and RadioButton icons

`ShapeCheckBox` �� `ShapeRadioButton` ֧�ָ�״̬ button Drawable��

| Attribute | Description |
| --- | --- |
| `shape_buttonDrawable` | Ĭ�ϰ�ťͼ�� |
| `shape_buttonPressedDrawable` | pressed ״̬ͼ�� |
| `shape_buttonCheckedDrawable` | checked ״̬ͼ�� |
| `shape_buttonDisabledDrawable` | disabled ״̬ͼ�� |
| `shape_buttonFocusedDrawable` | focused ״̬ͼ�� |
| `shape_buttonSelectedDrawable` | selected ״̬ͼ�� |

## Image Components

### ShapeTextView compound Drawable tint

`ShapeTextView` ֧�ֶ� `android:drawableStart`��`drawableTop`��`drawableEnd` ��
`drawableBottom` ͳһ���� state tint��Android `TextView` ֻ�ṩһ�� compound drawable
tint������ĸ�������ͬһ��״̬��ɫ��

| Attribute | Description |
| --- | --- |
| `shape_enableTint` | enabled ��ͨ tint��δ����ʱ����ͼƬ������ɫ |
| `shape_pressedTint` | pressed tint |
| `shape_checkedTint` | checked tint |
| `shape_disableTint` | disabled tint |
| `shape_focusedTint` | focused tint |
| `shape_selectedTint` | selected tint |
| `shape_tint` | `shape_enableTint` �ļ������� |
| `shape_disabledTint` | `shape_disableTint` �ļ������� |

`shape_checkedTint` ֻ���������ؼ��ܹ����� `checked` state ʱ�Ż�ƥ�䣻��ͨ
`ShapeTextView` ����û�� checked state��

```xml
<com.allynav.shape.view.ShapeTextView
    android:layout_width="120dp"
    android:layout_height="38dp"
    android:clickable="true"
    android:drawableStart="@mipmap/obstacles_points"
    android:text="�ϰ���"
    app:shape_pressedTint="#FF00C853"
    app:shape_disableTint="#FF808080" />
```

û������ `shape_enableTint` ʱ����ͨ״̬����ʾ `@mipmap/obstacles_points` ��ԭʼ��ɫ��
��Ҫ��ͨ״̬ҲͳһΪ��ɫʱ������ `app:shape_enableTint="#FFFFFFFF"`�������������
����ͬʱ����ʱ�����������ȡ�

```java
shapeTextView.getCompoundDrawableTintBuilder()
        .setPressedTintColor(0xFF00C853)
        .setDisableTintColor(0xFF808080)
        .intoTint();
```

### ShapeImageView state tint

`ShapeImageView` �� image tint ����ı� Shape background��shadow �� corner radius��

| Attribute | Description |
| --- | --- |
| `shape_enableTint` | enabled ��ͨ tint��δ����ʱ����ͼƬ������ɫ |
| `shape_pressedTint` | pressed tint |
| `shape_checkedTint` | checked tint |
| `shape_disableTint` | disabled tint |
| `shape_focusedTint` | focused tint |
| `shape_selectedTint` | selected tint |
| `shape_tint` | `shape_enableTint` �ļ������� |
| `shape_disabledTint` | `shape_disableTint` �ļ������� |

��ͨ `ShapeImageView` û�� checked state����� `shape_checkedTint` ��Ҫ��ʵ��
`Checkable` ����չ�ؼ�ʹ�ã�`pressed`��`disabled`��`focused` �� `selected` ����ֱ��
ͨ����Ӧ�� Android state ������

```xml
<com.allynav.shape.view.ShapeImageView
    android:layout_width="48dp"
    android:layout_height="48dp"
    android:src="@drawable/ic_location"
    app:shape_enableTint="#FF607D8B"
    app:shape_pressedTint="#FF1565C0"
    app:shape_selectedTint="#FF2E7D32"
    app:shape_disableTint="#FFBDBDBD" />
```

`ShapeImageView` Ҳ����˵� `android:tint`�����û���κ� tint ���ã��򱣳�
`android:src` ͼƬ������ɫ��

### ShapeImageView state src

| Attribute | Description |
| --- | --- |
| `shape_src` | Ĭ��ͼƬ��ȱʡʱʹ�� `android:src` |
| `shape_pressedSrc` | pressed ״̬ͼƬ |
| `shape_checkedSrc` | checked ״̬ͼƬ |
| `shape_disabledSrc` | disabled ״̬ͼƬ |
| `shape_focusedSrc` | focused ״̬ͼƬ |
| `shape_selectedSrc` | selected ״̬ͼƬ |

```xml
<com.allynav.shape.view.ShapeImageView
    android:layout_width="48dp"
    android:layout_height="48dp"
    android:src="@drawable/ic_normal"
    app:shape_pressedSrc="@drawable/ic_pressed"
    app:shape_selectedSrc="@drawable/ic_selected"
    app:shape_pressedTint="#FF1565C0"
    app:shape_selectedTint="#FF2E7D32" />
```

��ͨ `ShapeImageView` �� selected ״̬ͨ�� `setSelected(true)` �л���`checked` src ֻ
�ڿؼ�ȷʵ���� checked DrawableState ʱ��Ч������״̬��Ҫ�ؼ��ɵ��������
`android:clickable="true"`��

### Image blur shadow

`ShapeImageView` ���Բο� `BlurShadowImageView` ��ʹ�ó��������ݵ�ǰ src �� tint ���
Drawable �������ɴ�ͼƬ��ɫ��ģ��ͶӰ���ù���Ĭ�Ϲرգ�����ͨ `shape_shadowColor`
������Ӱ�໥������

| Attribute | Format | Default | Description |
| --- | --- | --- | --- |
| `shape_imageBlurShadowEnable` | boolean | `false` | �Ƿ��� image blur shadow |
| `shape_imageBlurShadowRadius` | dimension | `18dp` | blur radius |
| `shape_imageBlurShadowOffsetX` | dimension | `0dp` | ˮƽƫ�� |
| `shape_imageBlurShadowOffsetY` | dimension | `0dp` | ��ֱƫ�� |
| `shape_imageBlurShadowAlpha` | float | `0.45` | alpha����Χ `0..1` |
| `shape_imageBlurShadowBitmapScale` | float | `0.18` | �ͷֱ��� cache scale����Χ `0.05..1` |
| `shape_imageBlurShadowImageScale` | float | `0.86` | ����ͼƬ�������ţ���Χ `0.1..1` |

```xml
<com.allynav.shape.view.ShapeImageView
    android:layout_width="180dp"
    android:layout_height="180dp"
    android:scaleType="centerCrop"
    android:src="@drawable/cover"
    app:shape_radius="16dp"
    app:shape_imageBlurShadowEnable="true"
    app:shape_imageBlurShadowRadius="20dp"
    app:shape_imageBlurShadowOffsetY="8dp"
    app:shape_imageBlurShadowAlpha="0.55"
    app:shape_imageBlurShadowImageScale="0.84" />
```

Java ��̬����ʹ�ö��� Builder���� Builder �ĳߴ����Ϊ px��

```java
shapeImageView.getImageBlurShadowBuilder()
        .setEnabled(true)
        .setRadius(dpToPx(20))
        .setOffsetY(dpToPx(8))
        .setAlpha(0.55f)
        .setImageScale(0.84f);
```

ͶӰ����ͼƬ��tint���ߴ�� image matrix �仯ʱ�ؽ����ؼ��뿪 window ����ͷ� bitmap��
ͶӰ���� View �����߽�ü���������ؼ������㹻�ռ䣬��Ҫ�ڴ��� RecyclerView item ��
�޽��ƿ�����

## ShapeSwitchButton

`ShapeSwitchButton` ���� AndroidX `SwitchCompat`������ `ShapeButton` �����ࡣ������
checked���϶��л���animation��RTL��accessibility �� state save ��Ϊ�����ʹ��ͳһ��
Shape background��thumb �ɿؼ����ơ�

```xml
<com.allynav.shape.view.ShapeSwitchButton
    android:id="@+id/switch_enabled"
    android:layout_width="58dp"
    android:layout_height="36dp"
    android:checked="true"
    app:shape_radius="18dp"
    app:shape_solidColor="#FFDDDDDD"
    app:shape_solidCheckedColor="#FF40B5FF"
    app:shape_switchThumbColor="#FFFFFFFF"
    app:shape_switchThumbCheckedColor="#FFFFFFFF"
    app:shape_switchAnimationEnable="true" />
```

���ʹ�� `shape_solidColor` ��ʾ�ر�״̬��`shape_solidCheckedColor` ��ʾ����״̬��

| Attribute | Default | Description |
| --- | --- | --- |
| `shape_switchThumbColor` | `#FFFFFFFF` | �ر�״̬ thumb color |
| `shape_switchThumbCheckedColor` | fallback | checked thumb color |
| `shape_switchThumbPressedColor` | fallback | pressed thumb color |
| `shape_switchThumbDisabledColor` | `#FFBDBDBD` | disabled thumb color |
| `shape_switchThumbInset` | `2dp` | thumb ��� Drawable �߽�� inset |
| `shape_switchAnimationEnable` | `true` | �Ƿ��� checked position animation |

Java��

```java
ShapeSwitchButton switchButton = findViewById(R.id.switch_enabled);
switchButton.setOnCheckedChangeListener((button, checked) -> {
    // checked ��ʾ���ص�����״̬��
});
```

## ShapeScrollIndicator

`ShapeScrollIndicator` �Ƕ������ƵĹ���ָʾ����֧�� `ScrollView` ��
`HorizontalScrollView`����ͨ�� `ViewTreeObserver` �۲�Ŀ����������Ḳ��ҵ�����е�
`setOnScrollChangeListener`��

```xml
<com.allynav.shape.view.ShapeScrollIndicator
    android:id="@+id/scroll_indicator"
    android:layout_width="4dp"
    android:layout_height="match_parent"
    app:shape_indicatorTrackColor="#331B1C21"
    app:shape_indicatorColor="#4DECF7FF"
    app:shape_indicatorLength="0.2"
    app:shape_indicatorAlwaysShow="false" />
```

```java
ShapeScrollIndicator indicator = findViewById(R.id.scroll_indicator);
indicator.bindScrollView(scrollView);

// ���������
// indicator.bindHorizontalScrollView(horizontalScrollView);

// ҳ�����ٻ����Ŀ��ʱ����������ָ�Ŀ�� View ԭ���� scrollbar ���ã�
indicator.unbind();
```

���ҵ���Ѿ�����ע�����������������ԭ listener ��ת����

```java
indicator.bindScrollViewFromScrollListener(
        scrollView, scrollX, scrollY, oldScrollX, oldScrollY);
```

| Attribute | Format | Default | Description |
| --- | --- | --- | --- |
| `shape_indicatorOrientation` | `vertical` / `horizontal` | `vertical` | indicator direction |
| `shape_indicatorTrackColor` | color | `#331B1C21` | track color |
| `shape_indicatorColor` | color | `#4DECF7FF` | thumb color |
| `shape_indicatorLength` | float `0..1` | `0.2` | thumb ռ track �ı��� |
| `shape_indicatorTrackRound` | boolean | `true` | �Ƿ�ʹ�� round track/thumb |
| `shape_indicatorAnimationDuration` | integer | `500` | fade duration����λ ms |
| `shape_indicatorHideDelay` | integer | `1500` | ����ֹͣ���ӳ�����ʱ�䣬��λ ms |
| `shape_indicatorAlwaysShow` | boolean | `false` | �Ƿ�ʼ����ʾ |

Java API ��֧�� `setProgressPercent(0..1)` �ֶ����ý��ȣ�`setProcessPrecent()` ��Ϊ
���� ShadowLayout ��ʷƴд�����ķ���������ʷ���������� indicator length��

## ViewGroup Child Clipping

���� Shape ViewGroup ���ڻ����� View ʱʹ�������� Shape background һ�µ�Բ�ǻ���Բ
path ���� clipping��

- `ShapeLinearLayout`
- `ShapeFrameLayout`
- `ShapeRelativeLayout`
- `ShapeConstraintLayout`
- `ShapeRecyclerView`
- `ShapeRadioGroup`

���ͼƬ����Ƶ���Զ������ View �� RecyclerView item ����������� rounded corner ����
�������Ӱ����ʱ��clip path ��۳� shadow ռ�õ� inset��

������ֻ������ View �Ļ������򣬲��ı��� View �� measure��layout��click��touch ��
scroll event��`line` �� `ring` ������/���λ���ģ�ͣ�����Ϊ������ View �� rounded
corner container��

## Java Builder API

### ShapeDrawableBuilder

���� Shape �ؼ�������ͨ�� `getShapeDrawableBuilder()` ��ȡ��

| Category | Methods |
| --- | --- |
| Shape | `setType`��`setWidth`��`setHeight`��`setLineGravity` |
| Radius | `setRadius`��`setRadiusRelative`��`setTopRadius`��`setBottomRadius`��`setTopLeftRadius`��`setTopRightRadius`��`setBottomLeftRadius`��`setBottomRightRadius` |
| Fill state | `setSolidColor`��`setSolidPressedColor`��`setSolidCheckedColor`��`setSolidDisabledColor`��`setSolidFocusedColor`��`setSolidSelectedColor` |
| Fill gradient | `setSolidGradientColors`��`setSolidGradientOrientation`��`setSolidGradientAngle`��`setSolidGradientType`��`setSolidGradientCenterX`��`setSolidGradientCenterY`��`setSolidGradientRadius`��`clearSolidGradientColors` |
| Border | `setStrokeColor`��`setStrokePressedColor`��`setStrokeCheckedColor`��`setStrokeDisabledColor`��`setStrokeFocusedColor`��`setStrokeSelectedColor`��`setStrokeSize`��`setStrokeDashSize`��`setStrokeDashGap` |
| Border gradient | `setStrokeGradientColors`��`setStrokeGradientOrientation`��`setStrokeGradientAngle`��`clearStrokeGradientColors` |
| Ring | `setRingInnerRadiusSize`��`setRingInnerRadiusRatio`��`setRingThicknessSize`��`setRingThicknessRatio` |
| Shadow | `setShadowHidden`��`setShadowSize`��`setShadowColor`��`setShadowOffsetX`��`setShadowOffsetY`��`setShadowSpread`��`setShadowSymmetry`��`setShadowHiddenLeft`��`setShadowHiddenTop`��`setShadowHiddenRight`��`setShadowHiddenBottom`��`setShadowBitmapScale` |
| Ripple | `setRippleEnable`��`setRippleColor` |
| Click state | `setShapeClickable`��`setNonClickableBackgroundDrawable`��`setNonClickableBackgroundColor` |
| Custom background | `setBackgroundDrawable`��`setPressedBackgroundDrawable`��`setCheckedBackgroundDrawable`��`setDisabledBackgroundDrawable`��`setFocusedBackgroundDrawable`��`setSelectedBackgroundDrawable` |
| Apply | `intoBackground`��`clearBackground` |

���͵Ķ�̬ shadow ���ã�

```java
private int dpToPx(float value) {
    return Math.round(value * getResources().getDisplayMetrics().density);
}

shapeButton.getShapeDrawableBuilder()
        .setSolidColor(0xFFFFFFFF)
        .setTopRadius(dpToPx(18))
        .setBottomRadius(dpToPx(10))
        .setShadowSize(dpToPx(14))
        .setShadowColor(0x52000000)
        .setShadowOffsetY(dpToPx(5))
        .setShadowSpread(dpToPx(1))
        .setShadowSymmetry(false)
        .setShadowBitmapScale(0.5f)
        .setRippleEnable(true)
        .setRippleColor(0x1F000000)
        .intoBackground();
```

### TextColorBuilder and TextStateDelegate

```java
shapeTextView.getTextColorBuilder()
        .setTextColor(0xFFFFFFFF)
        .setTextPressedColor(0xFFE2E8F0)
        .setTextDisabledColor(0xFFF1F5F9)
        .setTextStrokeColor(0xFF000000)
        .setTextStrokeSize(dpToPx(1))
        .intoTextColor();

shapeTextView.getTextStateDelegate()
        .setPressedText("�ɿ��ύ")
        .setDisabledText("�ݲ�����")
        .setFocusedText("�����ύ");
```

`TextColorBuilder` �޸ĺ������� `intoTextColor()`��`TextStateDelegate` �� state text
setter ������ˢ�£�����Ҫ������� `into...()`��

### Image builders

```java
shapeImageView.getImageTintBuilder()
        .setEnableTintColor(0xFF607D8B)
        .setPressedTintColor(0xFF1565C0)
        .setSelectedTintColor(0xFF2E7D32)
        .setDisableTintColor(0xFFBDBDBD)
        .intoTint();

shapeImageView.getImageSourceBuilder()
        .setPressedSourceDrawable(AppCompatResources.getDrawable(
                this, R.drawable.ic_pressed))
        .setSelectedSourceDrawable(AppCompatResources.getDrawable(
                this, R.drawable.ic_selected))
        .intoSource();
```

`ImageTintBuilder` �޸ĺ���� `intoTint()`��`ImageSourceBuilder` �޸ĺ����
`intoSource()`����ĳ�� state setter ���� `null`�������Ƴ��� state ���ò����˵�Ĭ����Ϊ��

### ButtonDrawableBuilder

ֻ�� `ShapeCheckBox` �� `ShapeRadioButton` �ṩ `getButtonDrawableBuilder()`��

```java
shapeCheckBox.getButtonDrawableBuilder()
        .setButtonDrawable(AppCompatResources.getDrawable(
                this, R.drawable.ic_unchecked))
        .setButtonCheckedDrawable(AppCompatResources.getDrawable(
                this, R.drawable.ic_checked))
        .setButtonDisabledDrawable(AppCompatResources.getDrawable(
                this, R.drawable.ic_disabled))
        .intoButtonDrawable();
```

## State Priority

�������ı���ɫ���ı����ݡ�image tint��image src �� button Drawable ʹ��ͳһ�� state
ƥ��˳��

1. disabled
2. pressed
3. checked
4. focused
5. selected
6. enabled/default fallback

δ����ĳ�� state ʱ����˵�Ĭ��ֵ��Ĭ���ı����ջ��˵� `android:text` �����һ��
ҵ�� `setText()` �����ݡ�ShapeTextView �� Marquee internal selected �����������ҵ��
selected ƥ�䡣

## Compatibility Notes

### ShapeView compatibility

- XML ʹ�� `shape_*` ������Java ʹ�� ShapeView ���� `Builder`��
- ԭ�г��� ShapeView �ؼ������Ͱ�������Ϊ `com.allynav.shape...`��
- Builder �ĳߴ������ px��XML `dimension` �Ƽ�ʹ�� dp��
- ÿ�� Builder �޸ĺ�Ҫ���ö�Ӧ�� `into...()`������ֻ�޸����ڴ����ã������ؽ�
  Drawable��

### ShadowLayout compatibility

��Ӱ�ĺ���Ч�����ռ�ռλ��offset��spread���������غ� bitmap cache �Ѽ��ɣ������Ƕ�
ShadowLayout �� class-level drop-in replacement���ر��ǣ�

- `shape_shadow*` ������ ShadowLayout ԭ�� `hl_*` ������ͬ��
- ���ߵ� shadow �����ͱ߽����ģ�Ͳ���ȫͬ�壬���ܰ���ֵһһ�������ȫ��ͬ�����ء�
- ����� `ShapeScrollIndicator` ������ `setProcessPrecent()` ������ڣ����Ƽ�ʹ��ƴд
  ��ȷ�� `setProgressPercent()`��
- ShadowLayout ���е� `clickable=false` �����ڱ���ͨ�������� `shape_clickable` ��
  `shape_nonClickableBackground` ������Ҳ���ѿؼ�����ر��Ϊ disabled��

### Theme and Material

���ⲻ�����滻�������̵� theme��Ҳ����ֹ AppCompat/Material inflater ��������ͨ
`Button` �� Material inflater �滻Ϊ `MaterialButton` ���� theme/inflater ��Ϊ�����
ҳ��ͬʱʹ�� Material �ؼ����뱣֤���� Activity/Dialog ʹ�ö�Ӧ�� Material theme����
ͳһ AppCompat/Material �汾��

## License

����Ŀʹ�� Apache-2.0 License����Ŀ�вο�������ĵ��������ݼ�����֤��
[THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md)��

��Ҫ�ο���Ŀ��

- [ShapeView](https://github.com/getActivity/ShapeView)
- [ShapeDrawable](https://github.com/getActivity/ShapeDrawable)
- [ShadowLayout](https://github.com/lihangleo2/ShadowLayout)
- [AdaptiveTextView](https://github.com/AndrewSuan/AdaptiveTextView)
- [XUI AutoFitTextView](https://github.com/xuexiangjys/XUI)
