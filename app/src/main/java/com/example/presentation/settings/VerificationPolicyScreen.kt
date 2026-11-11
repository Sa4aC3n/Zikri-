package com.example.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationPolicyScreen(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "منهجية التوثيق والتحقق 📜",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier.testTag("policy_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "رجوع"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            },
            modifier = modifier.testTag("verification_policy_screen")
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
            ) {
                item {
                    PolicyCard(
                        title = "1. القاعدة الشرعية الأساسية",
                        content = "الالتزام التام بالحديث الصحيح والحسن الثابت عن النبي ﷺ، والآيات القرآنية الصريحة. لا يُنسب أي ذكر أو دعاء إلى رسول الله ﷺ إلا بعد التحقق من صحته وإسناده في كتب السنة المعتمدة."
                    )
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }

                item {
                    PolicyCard(
                        title = "2. المصادر الحديثية المعتمدة",
                        content = "• صحيح البخاري\n• صحيح مسلم\n• سنن أبي داود\n• جامع الترمذي\n• سنن النسائي\n• سنن ابن ماجه\n• مسند الإمام أحمد\n• تحقيقات الأئمة والمحققين المعتمدين."
                    )
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }

                item {
                    PolicyCard(
                        title = "3. درجات التوثيق في التطبيق",
                        content = "🟢 حديث صحيح: ثابت بأعلى درجات الصحة الإسنادية.\n\n🔵 من القرآن الكريم: آية ودعاء قرآني مع بيان السورة ورقم الآية.\n\n🟡 حديث حسن: مقبول للعمل به وثابت المعنى.\n\n⚪ أثر مأثور أو دعاء عام: وارد عن الصحابة أو دعاء صالح لا يخالف الشرع."
                    )
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }

                item {
                    PolicyCard(
                        title = "4. ضوابط المساعد الذكي (رفيق الذكر)",
                        content = "• يعتمد المساعد الذكي حصرًا على قاعدة بيانات التطبيق الموثقة (تقنية RAG).\n• منع الاختلاق والهلوسة منعًا باتًا.\n• عند السؤال عن الفتاوى والأحكام الفقهية الخاصة، يُوجه المستخدم فورًا لأهل العلم وجهات الإفتاء الرسمية."
                    )
                }

                item { Spacer(modifier = Modifier.height(12.dp)) }

                item {
                    PolicyCard(
                        title = "5. الخصوصية والعمل المحلي الكامل 🔒",
                        content = "• يعمل التطبيق محليًا بنسبة 100% دون إنترنت (Offline).\n• لا يتطلب أي تسجيل دخول أو إنشاء حساب أو جمع بيانات شخصية.\n• كافة إحصائيات التسبيح والورد والمفضلات تُحفظ في قاعدة بيانات هاتفك المحلية فقط ولا ترفع إلى أي خوادم أو تخزين سحابي."
                    )
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun PolicyCard(
    title: String,
    content: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 24.sp
            )
        }
    }
}
