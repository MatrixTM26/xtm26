<script>
  import { languages, repo, count } from '../../static/script/data.js'
  import { readTheme, applyTheme } from '../../static/script/theme.js'

  let { page } = $props()
  let theme = $state(readTheme())
  let open = $state(false)
  let root

  $effect(() => applyTheme(theme))
</script>

<svelte:window
  onkeydown={(event) => event.key === 'Escape' && (open = false)}
  onclick={(event) => !root.contains(event.target) && (open = false)}
  onhashchange={() => (open = false)}
/>

<div bind:this={root}>
  {#if open}
    <div class="menu" id="library-menu">
      <p>Select a language</p>
      {#each languages as item}
        <a href="#library-{item.id}" style="--tone: {item.tone}" onclick={() => (open = false)}>
          <i class="{item.icon} fa-fw"></i>
          <span>{item.name}</span>
          <small>{count(item) || 'soon'}</small>
        </a>
      {/each}
    </div>
  {/if}
  <nav class="dock" aria-label="Main">
    <a href="#home" class:active={page === 'home'}><i class="fa-solid fa-house"></i><span>Home</span></a>
    <a href="#docs" class:active={page === 'docs'}><i class="fa-solid fa-book"></i><span>Docs</span></a>
    <button class:active={page === 'library' || open} aria-expanded={open} aria-controls="library-menu" onclick={() => (open = !open)}>
      <i class="fa-solid fa-layer-group"></i><span>Library</span>
    </button>
    <button onclick={() => (theme = theme === 'dark' ? 'light' : 'dark')}>
      <i class="fa-solid {theme === 'dark' ? 'fa-sun' : 'fa-moon'}"></i><span>Theme</span>
    </button>
    <a href={repo}><i class="fa-brands fa-github"></i><span>GitHub</span></a>
  </nav>
</div>
