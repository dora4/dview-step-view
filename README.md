dview-step-view ![Release](https://jitpack.io/v/dora4/dview-step-view.svg)
--------------------------------

#### Gradle依赖配置

```groovy
// 添加以下代码到项目根目录下的build.gradle
allprojects {
    repositories {
        maven { url "https://jitpack.io" }
    }
}
// 添加以下代码到app模块的build.gradle
dependencies {
    implementation 'com.github.dora4:dview-step-view:1.0'
}
```

#### 控件使用

NODE样式。

```xml
<dora.widget.DoraStepView
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:dview_sv_style="node"
    app:dview_sv_totalStep="3"
    app:dview_sv_currentStep="2"
    app:dview_sv_showStepNumber="true"
    app:dview_sv_progressColor="#FF5722"
    app:dview_sv_unProgressColor="#D9D9D9"
    app:dview_sv_stepNumberProgressColor="#FF5722"
    app:dview_sv_stepNumberUnProgressColor="#999999"
    app:dview_sv_stepNumberTextSize="12sp"
    app:dview_sv_stepSpacing="8dp"
    app:dview_sv_nodeRadius="5dp"
    app:dview_sv_nodeLineWidth="2dp"
    app:dview_sv_nodeNumberSpacing="4dp" />
```

BOX样式。

```xml
<dora.widget.DoraStepView
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    app:dview_sv_style="box"
    app:dview_sv_totalStep="3"
    app:dview_sv_currentStep="2"
    app:dview_sv_showStepNumber="true"
    app:dview_sv_stepSpacing="6dp"
    app:dview_sv_stepHeight="32dp"
    app:dview_sv_cornerRadius="4dp"
    app:dview_sv_progressColor="#FF5722"
    app:dview_sv_unProgressColor="#E0E0E0"
    app:dview_sv_stepNumberProgressColor="#FFFFFF"
    app:dview_sv_stepNumberUnProgressColor="#999999"
    app:dview_sv_stepNumberTextSize="13sp"
    app:dview_sv_stepNumberBold="true" />
```

```kotlin
val stepView = findViewById<DoraStepView>(
    R.id.stepView
)

stepView.setStyle(
    DoraStepView.Style.BOX
)

stepView.setProgress(
    currentStep = 2,
    totalStep = 3
)

stepView.setStepSpacingDp(6f)
stepView.setStepHeightDp(32f)

stepView.setProgressColor(
    "#FF5722".toColorInt()
)

stepView.setUnProgressColor(
    "#E0E0E0".toColorInt()
)

stepView.setStepNumberProgressColor(
    "#FFFFFF".toColorInt()
)

stepView.setStepNumberUnProgressColor(
    "#999999".toColorInt()
)

stepView.setStepNumberTextSizeSp(13f)
stepView.setStepNumberBold(true)
stepView.setProgress(2, 3)
```

