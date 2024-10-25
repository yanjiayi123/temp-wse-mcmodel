<template>
  <div class="tree-node">
    <div class="node-content" @click="toggleExpand">
      <span v-if="node.children && node.children.length" class="expand-icon">
        {{ isExpanded ? '▼' : '▶' }}
      </span>
      <span>{{ node.name }}</span>
    </div>
    <div v-if="isExpanded && node.children && node.children.length" class="node-children">
      <TreeView v-for="(child, index) in node.children" :key="index" :node="child" />
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, PropType, ref } from 'vue'

interface TreeNode {
  name: string;
  children?: TreeNode[];
}

export default defineComponent({
  name: 'TreeView',
  props: {
    node: {
      type: Object as PropType<TreeNode>,
      required: true
    }
  },
  setup() {
    const isExpanded = ref(true)

    const toggleExpand = () => {
      isExpanded.value = !isExpanded.value
    }

    return { isExpanded, toggleExpand }
  }
})
</script>

<style scoped>
.tree-node {
  padding-left: 1em;
}

.node-content {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0.25em 0;
}

.expand-icon {
  margin-right: 0.5em;
  font-size: 0.8em;
}

.node-children {
  margin-left: 1em;
}
</style>