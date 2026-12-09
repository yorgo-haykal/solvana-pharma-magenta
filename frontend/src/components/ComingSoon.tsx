interface ComingSoonProps {
  title: string
}

function ComingSoon({ title }: ComingSoonProps) {
  return (
    <section>
      <h1>{title}</h1>
      <p>This page will be available in a later block.</p>
    </section>
  )
}

export default ComingSoon
