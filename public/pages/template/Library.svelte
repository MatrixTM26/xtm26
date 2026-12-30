<script>
  import { repo, count } from '../../static/script/data.js'

  let { item } = $props()
  let filter = $state('all')
  let groups = $derived(item.groups.filter(([name]) => filter === 'all' || name === filter))
</script>

<div style="--tone: {item.tone}" class="library">
  <header class="sheet">
    <h2><i class="{item.icon} fa-fw"></i> {item.name}</h2>
    <p>{count(item) ? `${count(item)} modules in ${item.groups.length} packages` : 'No code published yet'}</p>
    <a class="button" href="{repo}/tree/HEAD/{item.id}"><i class="fa-brands fa-github"></i> View source</a>
  </header>
  {#if count(item)}
    <p class="tabs">
      {#each ['all', ...item.groups.map(([name]) => name)] as name}
        <button class="button" class:solid={filter === name} aria-pressed={filter === name} onclick={() => (filter = name)}>{name}</button>
      {/each}
    </p>
    {#each groups as [name, icon, modules]}
      <h3><i class={icon}></i> {name}</h3>
      <ul class="grid">
        {#each modules as [title, text]}
          <li class="card"><h4>{title}</h4><p>{text}</p></li>
        {/each}
      </ul>
    {/each}
  {:else}
    <p class="empty"><i class="fa-regular fa-paper-plane"></i> This sheet is still unfolded. {item.name} modules are not here yet.</p>
  {/if}
</div>
