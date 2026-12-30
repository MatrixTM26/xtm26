<script>
  import Home from './template/Home.svelte'
  import Docs from './template/Docs.svelte'
  import Library from './template/Library.svelte'
  import Dock from './template/Dock.svelte'
  import { languages, repo, mail } from '../static/script/data.js'

  let hash = $state(location.hash.slice(1))
  let selected = $derived(languages.find((item) => `library-${item.id}` === hash))
  let page = $derived(selected ? 'library' : hash === 'docs' ? 'docs' : 'home')

  function navigate() {
    hash = location.hash.slice(1)
    scrollTo({ top: 0, behavior: 'instant' })
  }
</script>

<svelte:window onhashchange={navigate} />

<div class="shards" aria-hidden="true"><i></i><i></i><i></i><i></i><i></i></div>
<main>
  {#key hash}
    <div class="page">
      {#if page === 'library'}
        <Library item={selected} />
      {:else if page === 'docs'}
        <Docs />
      {:else}
        <Home />
      {/if}
    </div>
  {/key}
  <footer>
    <p>xtm26 library · GNU AGPL v3</p>
    <p><a href="{repo}/blob/HEAD/LICENSE">License</a><a href="mailto:{mail}">Contact</a></p>
  </footer>
</main>
<Dock {page} />
