package com.koining.cardpocket.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.koining.cardpocket.data.VaultItem

const val BANK_CARD_STACK_THRESHOLD = 3
private val CARD_HEIGHT = 218.dp
private val STACKED_PEEK_STEP = 70.dp
private val EXPANDED_STEP = 230.dp

/**
 * Stacked wallet deck for bank cards (threshold >= 3 cards).
 * - In collapsed mode, each rear card exposes its top 70dp header (bank name, title, category, favorite),
 *   and tapping any exposed card header opens that card's detail screen directly.
 * - Tapping the white-bg/black-text "展开全部 / 收起" pill animates all cards with ColorOS 17 spring physics.
 */
@OptIn(androidx.compose.animation.ExperimentalSharedTransitionApi::class)
@Composable
fun StackedBankCardDeck(
    bankCards: List<VaultItem>,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onOpenItem: (String) -> Unit,
    onOpenItemWithOrigin: ((String, android.graphics.Rect, android.graphics.Bitmap?) -> Unit)? = null,
    onToggleFavorite: (String) -> Unit,
    onCopyCardNumber: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (bankCards.isEmpty()) return

    val targetTotalHeight = if (isExpanded) {
        CARD_HEIGHT + EXPANDED_STEP * (bankCards.size - 1)
    } else {
        CARD_HEIGHT + STACKED_PEEK_STEP * (bankCards.size - 1)
    }

    val animatedHeight by animateDpAsState(
        targetValue = targetTotalHeight,
        animationSpec = spring(
            dampingRatio = 0.80f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "deck_total_height"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "银行卡 (${bankCards.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            LuminousPillButton(
                text = if (isExpanded) "收起卡叠" else "展开全部",
                leadingIcon = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                height = 34.dp,
                onClick = onToggleExpanded
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(animatedHeight)
        ) {
            val lastIdx = bankCards.lastIndex
            val sharedScope = LocalSharedTransitionScope.current
            val returningCardId = LocalReturningBankCardId.current
            val returningIndex = if (!isExpanded && returningCardId != null) {
                bankCards.indexOfFirst { it.id == returningCardId }
            } else {
                -1
            }

            bankCards.forEachIndexed { index, item ->
                val bankData = item.bankCard ?: return@forEachIndexed
                val targetOffsetY = if (isExpanded) {
                    EXPANDED_STEP * index
                } else {
                    STACKED_PEEK_STEP * index
                }
                val offsetY by animateDpAsState(
                    targetValue = targetOffsetY,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "card_offset_$index"
                )

                val depthFromFront = (lastIdx - index).coerceAtMost(4)
                val targetScale = if (isExpanded) 1f else (1f - depthFromFront * 0.018f)
                val cardScale by animateFloatAsState(
                    targetValue = targetScale,
                    animationSpec = spring(
                        dampingRatio = 0.80f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "card_scale_$index"
                )

                val overlayFrontModifier = if (
                    !isExpanded &&
                    returningIndex in 0 until index &&
                    sharedScope != null
                ) {
                    with(sharedScope) {
                        Modifier.renderInSharedTransitionScopeOverlay(
                            renderInOverlay = { isTransitionActive },
                            zIndexInOverlay = index.toFloat()
                        )
                    }
                } else {
                    Modifier
                }

                BankCardVisual(
                    title = item.title,
                    bankCard = bankData,
                    isFavorite = item.isFavorite,
                    revealNumber = false,
                    onClick = { onOpenItem(item.id) },
                    onClickWithOrigin = if (onOpenItemWithOrigin != null) {
                        { bounds, bmp -> onOpenItemWithOrigin(item.id, bounds, bmp) }
                    } else null,
                    onToggleFavorite = { onToggleFavorite(item.id) },
                    onCopyCardNumber = { onCopyCardNumber(bankData.cardNumber) },
                    modifier = Modifier
                        .offset(y = offsetY)
                        .zIndex(index.toFloat())
                        .then(overlayFrontModifier)
                        .graphicsLayer {
                            scaleX = cardScale
                            scaleY = cardScale
                        }
                        .sharedBankCardTransition(
                            cardId = item.id,
                            zIndexInOverlay = if (!isExpanded) index.toFloat() else 0f
                        )
                )
            }
        }
    }
}
