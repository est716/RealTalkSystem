<script setup>
defineProps({ tags: Array, label: String })
const selected = defineModel({ required: true })

// 多選時仍可取消任意已選項目。
function toggle(id) {
  if (selected.value.includes(id)) selected.value = selected.value.filter(item => item !== id)
  else if (selected.value.length < 3) selected.value = [...selected.value, id]
}
</script>
<template>
  <div class="picker" role="group" :aria-label="label">
    <div class="row"><strong>{{ label }}</strong> {{ selected.length }} / 3
      <button type="button" v-if="selected.length" @click="selected=[]">清除</button>
    </div>
    <div class="choices">
      <button v-for="tag in tags" :key="tag.id" type="button"
        :aria-pressed="selected.includes(tag.id)"
        :disabled="selected.length >= 3 && !selected.includes(tag.id)"
        @click="toggle(tag.id)">{{ tag.displayName }}</button>
    </div>
  </div>
</template>
<style scoped>
.picker{margin:14px 0;font-size:14px;color:var(--muted)}
.row{min-height:36px}
strong{color:#30284c}
.row button{margin-left:auto;color:var(--purple)}
.choices{display:flex;flex-wrap:wrap;gap:7px;max-height:200px;overflow:auto;padding:3px}
.choices button{border:1px solid var(--line);border-radius:20px;padding:6px 12px;overflow-wrap:anywhere}
.choices [aria-pressed=true]{color:white;background:var(--purple);border-color:var(--purple)}
.choices :disabled{opacity:.45}
</style>
