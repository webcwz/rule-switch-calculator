<script setup>
import { onMounted, onUnmounted, ref } from 'vue'

const display = ref('0')
const expression = ref('')
const firstOperand = ref(null)
const pendingOperator = ref(null)
const waitingForOperand = ref(false)
const error = ref('')
const loading = ref(false)
const calculationMode = ref('standard')

const apiOperator = { '×': '*', '÷': '/' }
const displayOperator = { '*': '×', '/': '÷' }
const keyboardOperator = { '*': '×', '/': '÷' }
const apiBaseUrl = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/+$/, '')

function format(value) {
  if (!Number.isFinite(value)) return '错误'
  return String(Number(value.toPrecision(12)))
}

function inputDigit(digit) {
  error.value = ''
  if (waitingForOperand.value) {
    display.value = digit
    waitingForOperand.value = false
  } else if (display.value === '0') {
    display.value = digit
  } else if (display.value.replace('-', '').length < 15) {
    display.value += digit
  }
}

function inputDot() {
  error.value = ''
  if (waitingForOperand.value) {
    display.value = '0.'
    waitingForOperand.value = false
  } else if (!display.value.includes('.')) {
    display.value += '.'
  }
}

function backspace() {
  if (waitingForOperand.value || loading.value) return
  error.value = ''
  display.value = display.value.length > 1 ? display.value.slice(0, -1) : '0'
  if (display.value === '-') display.value = '0'
}

function clearAll() {
  display.value = '0'
  expression.value = ''
  firstOperand.value = null
  pendingOperator.value = null
  waitingForOperand.value = false
  error.value = ''
}

// 将操作数和运算符作为 JSON 发给后端，并返回后端计算的结果。
async function requestCalculation(a, b, operator) {
  const response = await fetch(`${apiBaseUrl}/api/calculate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ a: Number(a), b: Number(b), operator, mode: calculationMode.value })
  })
  let data = {}
  try {
    data = await response.json()
  } catch {
    // 后端未返回 JSON 时走下面的统一错误提示
  }
  if (!response.ok) {
    throw new Error(data.error || '计算失败，请确认后端服务已启动')
  }
  return data.result
}

// 等号按钮的处理入口：准备操作数，调用后端，并更新计算器显示状态。
async function equals(clearState = true) {
  if (pendingOperator.value === null || firstOperand.value === null || loading.value) return

  const a = firstOperand.value
  const b = Number(display.value)
  const operator = pendingOperator.value
  loading.value = true
  error.value = ''

  try {
    const result = await requestCalculation(a, b, operator)
    display.value = format(result)
    expression.value = `${format(a)} ${displayOperator[operator] || operator} ${format(b)} =`
    firstOperand.value = clearState ? null : result
    pendingOperator.value = clearState ? null : operator
    waitingForOperand.value = clearState
  } catch (e) {
    error.value = e.message || '计算失败'
    expression.value = ''
    firstOperand.value = null
    pendingOperator.value = null
    waitingForOperand.value = true
  } finally {
    loading.value = false
  }
}

async function chooseOperator(symbol) {
  if (loading.value) return
  error.value = ''

  if (pendingOperator.value !== null && !waitingForOperand.value && firstOperand.value !== null) {
    await equals(false)
    if (error.value) return
  }

  firstOperand.value = Number(display.value)
  pendingOperator.value = apiOperator[symbol] || symbol
  expression.value = `${format(firstOperand.value)} ${symbol}`
  waitingForOperand.value = true
}

function handleKeydown(event) {
  const key = event.key
  if (/^[0-9]$/.test(key)) {
    inputDigit(key)
  } else if (key === '.') {
    inputDot()
  } else if (['+', '-', '*', '/'].includes(key)) {
    chooseOperator(keyboardOperator[key] || key)
  } else if (key === 'Enter' || key === '=') {
    event.preventDefault()
    equals()
  } else if (key === 'Backspace') {
    backspace()
  } else if (key === 'Escape') {
    clearAll()
  }
}

onMounted(() => window.addEventListener('keydown', handleKeydown))
onUnmounted(() => window.removeEventListener('keydown', handleKeydown))
</script>

<template>
  <main class="page">
    <section class="calculator">
      <header class="header">
        <div class="brand"><span class="brand-dot"></span> Vue Calc</div>
        <span class="badge">Vue 3 + Java</span>
      </header>

      <label class="mode-control">
        <span>计算规则</span>
        <select v-model="calculationMode" aria-label="计算规则">
          <option value="standard">标准（除法保留 10 位）</option>
          <option value="financial">金融（结果保留 2 位）</option>
        </select>
      </label>

      <div class="screen">
        <div class="expression">{{ loading ? '计算中…' : expression || ' ' }}</div>
        <div class="display" :class="{ 'display-error': error }">{{ error || display }}</div>
      </div>

      <div class="keypad">
        <button class="key key-fn" @click="clearAll">C</button>
        <button class="key key-fn" @click="backspace">⌫</button>
        <button class="key key-op" :class="{ active: pendingOperator === '/' }" @click="chooseOperator('÷')">÷</button>
        <button class="key key-op" :class="{ active: pendingOperator === '*' }" @click="chooseOperator('×')">×</button>

        <button class="key" @click="inputDigit('7')">7</button>
        <button class="key" @click="inputDigit('8')">8</button>
        <button class="key" @click="inputDigit('9')">9</button>
        <button class="key key-op" :class="{ active: pendingOperator === '-' }" @click="chooseOperator('-')">−</button>

        <button class="key" @click="inputDigit('4')">4</button>
        <button class="key" @click="inputDigit('5')">5</button>
        <button class="key" @click="inputDigit('6')">6</button>
        <button class="key key-op" :class="{ active: pendingOperator === '+' }" @click="chooseOperator('+')">+</button>

        <button class="key" @click="inputDigit('1')">1</button>
        <button class="key" @click="inputDigit('2')">2</button>
        <button class="key" @click="inputDigit('3')">3</button>
        <button class="key key-equals" :disabled="loading" @click="equals()">=</button>

        <button class="key key-zero" @click="inputDigit('0')">0</button>
        <button class="key" @click="inputDot()">.</button>
      </div>

      <footer class="footer">支持键盘输入 · 计算由 Java 后端完成</footer>
    </section>
  </main>
</template>

<style scoped>
.page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 24px;
}

.calculator {
  width: 100%;
  max-width: 380px;
  padding: 24px;
  border-radius: 24px;
  background: rgba(255, 255, 255, 0.92);
  box-shadow: 0 24px 60px rgba(49, 46, 129, 0.14), 0 2px 8px rgba(49, 46, 129, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.9);
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.mode-control {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
  color: #64748b;
  font-size: 13px;
}

.mode-control select {
  max-width: 72%;
  padding: 8px 10px;
  border: 1px solid #cbd5e1;
  border-radius: 8px;
  background: #fff;
  color: #334155;
  font: inherit;
}

.brand {
  font-size: 18px;
  font-weight: 700;
  color: #312e81;
  display: flex;
  align-items: center;
  gap: 8px;
}

.brand-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: linear-gradient(135deg, #6366f1, #a855f7);
  box-shadow: 0 0 0 4px rgba(99, 102, 241, 0.12);
}

.badge {
  font-size: 11px;
  color: #6366f1;
  background: #eef2ff;
  padding: 5px 10px;
  border-radius: 999px;
  font-weight: 600;
}

.screen {
  background: #f8fafc;
  border: 1px solid #e2e8f0;
  border-radius: 16px;
  padding: 16px 18px;
  text-align: right;
  margin-bottom: 18px;
  min-height: 104px;
}

.expression {
  font-size: 13px;
  color: #94a3b8;
  height: 20px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.display {
  margin-top: 10px;
  font-size: 40px;
  font-weight: 700;
  line-height: 1.15;
  color: #0f172a;
  word-break: break-all;
}

.display-error {
  color: #dc2626;
  font-size: 22px;
}

.keypad {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.key {
  height: 62px;
  border: none;
  border-radius: 14px;
  background: #f1f5f9;
  color: #1e293b;
  font-size: 20px;
  font-weight: 600;
  cursor: pointer;
  transition: transform 0.12s ease, background 0.18s ease, box-shadow 0.18s ease;
}

.key:hover {
  background: #e2e8f0;
}

.key:active {
  transform: scale(0.95);
}

.key-fn {
  color: #64748b;
  background: #e2e8f0;
}

.key-op {
  color: #4f46e5;
  background: #eef2ff;
  font-size: 24px;
}

.key-op:hover {
  background: #e0e7ff;
}

.key-op.active {
  background: #4f46e5;
  color: #fff;
  box-shadow: 0 6px 16px rgba(79, 70, 229, 0.3);
}

.key-equals {
  grid-row: span 2;
  color: #fff;
  background: linear-gradient(135deg, #6366f1, #8b5cf6);
  box-shadow: 0 8px 20px rgba(99, 102, 241, 0.28);
  font-size: 26px;
}

.key-equals:hover {
  background: linear-gradient(135deg, #4f46e5, #7c3aed);
}

.key-equals:disabled {
  opacity: 0.6;
  cursor: wait;
}

.key-zero {
  grid-column: span 2;
}

.footer {
  margin-top: 18px;
  text-align: center;
  font-size: 12px;
  color: #94a3b8;
}

@media (max-width: 420px) {
  .calculator {
    padding: 18px;
  }

  .key {
    height: 56px;
  }
}
</style>
