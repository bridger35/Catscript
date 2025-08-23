<script setup lang="ts">

/*
ref creates reactive references, allowing the component to track and respond
to changes in state (e.g. hover status). Part of Vue’s Composition API
*/
import { ref } from 'vue'


/*
props allow the component to accept data from its parent
making it reusable across different slides
*/
const props = defineProps({
  class: {
    type: String,
  },
  layoutClass: {
    type: String,
  },
})

const isHovered = ref(false)
</script>

<template>
  <!--
  code-hovered class will dynamically be added to col-right if
  isHovered is true, thus implementing style changes.

  props.layoutClass adds styles of parent class (i.e. layoutClass)
   -->
  <div class="slidev-layout two-columns w-full h-full grid"
       :class="[props.layoutClass, { 'code-hovered': isHovered }]" style="max-width: 100%;" >
    <div class="col-left" :class="[props.class, { 'left-hidden': isHovered }]">
      <slot />
    </div>
    <!-- event listeners control code block’s expansion and contraction. -->
    <div
        class="col-right"
        :class="props.class"
        style="width: 100%;"
        @mouseenter="isHovered = true"
        @mouseleave="isHovered = false"
    >
      <div class="code-wrapper">
        <slot name="right" />
      </div>
    </div>
  </div>
</template>

<style>
/* Parent layout container */
.slidev-layout.two-columns {
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: 1fr 1fr;
  width: 100%;
}

/* Right column positioning */
.slidev-layout .col-right {
  position: relative;
  overflow: visible;
}

/* Base code-wrapper */
.col-right .code-wrapper {
  position: absolute;
  left: 0;
  width: auto;
  max-width: 100%;
  max-height: 100%;
  overflow: scroll;
  padding: 10px;
  transition: 0.5s ease;
}

.slidev-layout div.col-left.left-hidden {
  opacity: 0;
  visibility: hidden;
  transition: /* cubic-benzier for better than ease animation */
      opacity 0.5s cubic-bezier(.2,.9,.2,1),
      transform 0.5s cubic-bezier(.2,.9,.2,1),
      visibility 0s linear 0.5s; /* visibility flips after the opacity finishes */
}

/* Hover expansion */
@media (hover: hover) {
  .col-right:hover .code-wrapper {
    transform: translateY(0%) translateX(-50%); /* slide in */
    width: auto;
    max-width: 200%;
  }
}

/* Code block styling */
pre.shiki.shiki-themes.vitesse-dark.vitesse-light.slidev-code {
  position: relative;
  margin: 0;
  padding: 1rem;
  box-sizing: border-box;
  width: 100%;
  overflow: auto;
}

/* Override for styles.css */
pre.slidev-code {
  transform: scale(1);
  padding: 0;
}

/* small-screen adjustments */
@media (max-width: 768px) {
  .slidev-layout.two-columns {
    grid-template-columns: 1fr;
  }

  /* code-wrapper constrain height */
  .col-right .code-wrapper {
    position: relative;
    top: auto;
    left: auto;
    width: 100%;
    max-height: 60vh;
    height: auto;
    transition: none;
  }

  .col-right:hover .code-wrapper {
    left: auto;
    width: 100%;
    height: 100%;
    max-height: 30vh;
  }
}
</style>