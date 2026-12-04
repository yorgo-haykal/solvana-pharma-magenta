interface ComingSoonProps {
  title: string
}

function ComingSoon({ title }: ComingSoonProps) {
  return (
    <section>
      <h1>{title}</h1>
      <p>Cette page sera disponible dans un prochain bloc.</p>
    </section>
  )
}

export default ComingSoon
