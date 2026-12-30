<script>
  import { languages, repo } from '../../static/script/data.js'
  import { readTheme, applyTheme } from '../../static/script/theme.js'

  let theme = $state(readTheme())

  $effect(() => applyTheme(theme))
</script>

<nav class="dock" aria-label="Sections">
  <a href="#top"><i class="fa-solid fa-house"></i><span>Home</span></a>
  {#each languages as item}
    <a href="#{item.id}"><i class={item.icon}></i><span>{item.name}</span></a>
  {/each}
  <a href={repo}><i class="fa-brands fa-github"></i><span>GitHub</span></a>
  <button onclick={() => (theme = theme === 'dark' ? 'light' : 'dark')}>
    <i class="fa-solid {theme === 'dark' ? 'fa-sun' : 'fa-moon'}"></i><span>Theme</span>
  </button>
</nav>
